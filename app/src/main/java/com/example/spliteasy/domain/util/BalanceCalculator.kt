package com.example.spliteasy.domain.util

import com.example.spliteasy.data.local.entity.BillEntity
import com.example.spliteasy.data.local.entity.BillParticipantEntity
import com.example.spliteasy.data.local.entity.MemberEntity
import com.example.spliteasy.data.local.entity.SettlementEntity
import com.example.spliteasy.domain.model.MemberBalance
import com.example.spliteasy.domain.model.SimplifiedDebt
import kotlin.math.abs
import kotlin.math.min

object BalanceCalculator {

    fun calculateMemberBalances(
        members: List<MemberEntity>,
        bills: List<BillEntity>,
        participantsByBill: Map<Long, List<BillParticipantEntity>>,
        settlements: List<SettlementEntity>
    ): List<MemberBalance> {
        val paidMap = members.associate { it.id to 0.0 }.toMutableMap()
        val shareMap = members.associate { it.id to 0.0 }.toMutableMap()
        val settlementAdjMap = members.associate { it.id to 0.0 }.toMutableMap()

        // Sum paid amounts
        for (bill in bills) {
            val currentPaid = paidMap[bill.paidByMemberId] ?: 0.0
            paidMap[bill.paidByMemberId] = currentPaid + bill.totalAmount

            val participants = participantsByBill[bill.id] ?: emptyList()
            for (p in participants) {
                val currentShare = shareMap[p.memberId] ?: 0.0
                shareMap[p.memberId] = currentShare + p.owedAmount
            }
        }

        // Apply settlements: payer sent money to payee
        // Payer paid out -> balance increases by amount
        // Payee received money -> balance decreases by amount
        for (s in settlements) {
            val payerAdj = settlementAdjMap[s.payerMemberId] ?: 0.0
            settlementAdjMap[s.payerMemberId] = payerAdj + s.amount

            val payeeAdj = settlementAdjMap[s.payeeMemberId] ?: 0.0
            settlementAdjMap[s.payeeMemberId] = payeeAdj - s.amount
        }

        return members.map { member ->
            val totalPaid = paidMap[member.id] ?: 0.0
            val totalShare = shareMap[member.id] ?: 0.0
            val settlementAdj = settlementAdjMap[member.id] ?: 0.0

            // Net balance = Total Paid - Total Share + Settlement Adjustments
            val netBalance = totalPaid - totalShare + settlementAdj

            MemberBalance(
                memberId = member.id,
                name = member.name,
                upiId = member.upiId,
                totalPaid = totalPaid,
                totalShare = totalShare,
                netBalance = netBalance
            )
        }
    }

    /**
     * Simplifies balances to minimum settlement transactions.
     */
    fun calculateSimplifiedDebts(
        memberBalances: List<MemberBalance>
    ): List<SimplifiedDebt> {
        val memberMap = memberBalances.associateBy { it.memberId }

        // Debtors owe money (netBalance < -0.01)
        val debtors = memberBalances
            .filter { it.netBalance < -0.01 }
            .map { Pair(it.memberId, abs(it.netBalance)) }
            .toMutableList()

        // Creditors are owed money (netBalance > 0.01)
        val creditors = memberBalances
            .filter { it.netBalance > 0.01 }
            .map { Pair(it.memberId, it.netBalance) }
            .toMutableList()

        val results = mutableListOf<SimplifiedDebt>()

        var dIndex = 0
        var cIndex = 0

        while (dIndex < debtors.size && cIndex < creditors.size) {
            val debtor = debtors[dIndex]
            val creditor = creditors[cIndex]

            val settleAmount = min(debtor.second, creditor.second)

            if (settleAmount > 0.01) {
                val debtorMember = memberMap[debtor.first]
                val creditorMember = memberMap[creditor.first]

                if (debtorMember != null && creditorMember != null) {
                    results.add(
                        SimplifiedDebt(
                            debtorMemberId = debtorMember.memberId,
                            debtorName = debtorMember.name,
                            debtorUpiId = debtorMember.upiId,
                            creditorMemberId = creditorMember.memberId,
                            creditorName = creditorMember.name,
                            creditorUpiId = creditorMember.upiId,
                            amount = Math.round(settleAmount * 100.0) / 100.0
                        )
                    )
                }
            }

            debtors[dIndex] = Pair(debtor.first, debtor.second - settleAmount)
            creditors[cIndex] = Pair(creditor.first, creditor.second - settleAmount)

            if (debtors[dIndex].second < 0.01) {
                dIndex++
            }
            if (creditors[cIndex].second < 0.01) {
                cIndex++
            }
        }

        return results
    }
}
