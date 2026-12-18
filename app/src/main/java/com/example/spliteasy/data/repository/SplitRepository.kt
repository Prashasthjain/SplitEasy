package com.example.spliteasy.data.repository

import com.example.spliteasy.data.local.AppDatabase
import com.example.spliteasy.data.local.entity.BillEntity
import com.example.spliteasy.data.local.entity.BillParticipantEntity
import com.example.spliteasy.data.local.entity.GroupEntity
import com.example.spliteasy.data.local.entity.MemberEntity
import com.example.spliteasy.data.local.entity.SettlementEntity
import com.example.spliteasy.domain.model.GroupDetailSummary
import com.example.spliteasy.domain.model.MemberBalance
import com.example.spliteasy.domain.model.SimplifiedDebt
import com.example.spliteasy.domain.util.BalanceCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SplitRepository(private val database: AppDatabase) {

    val allGroups: Flow<List<GroupEntity>> = database.groupDao().getAllGroupsFlow()

    fun getGroupFlow(groupId: Long): Flow<GroupEntity?> {
        return database.groupDao().getGroupFlowById(groupId)
    }

    fun getMembersFlow(groupId: Long): Flow<List<MemberEntity>> {
        return database.memberDao().getMembersByGroupFlow(groupId)
    }

    fun getBillsFlow(groupId: Long): Flow<List<BillEntity>> {
        return database.billDao().getBillsByGroupFlow(groupId)
    }

    fun getSettlementsFlow(groupId: Long): Flow<List<SettlementEntity>> {
        return database.settlementDao().getSettlementsByGroupFlow(groupId)
    }

    fun getGroupSummaryFlow(groupId: Long): Flow<GroupDetailSummary?> {
        return combine(
            database.groupDao().getGroupFlowById(groupId),
            database.memberDao().getMembersByGroupFlow(groupId),
            database.billDao().getBillsByGroupFlow(groupId),
            database.settlementDao().getSettlementsByGroupFlow(groupId)
        ) { group, members, bills, settlements ->
            if (group == null) return@combine null

            val participantsByBill = mutableMapOf<Long, List<BillParticipantEntity>>()
            for (bill in bills) {
                participantsByBill[bill.id] = database.billDao().getParticipantsForBill(bill.id)
            }

            val memberBalances = BalanceCalculator.calculateMemberBalances(
                members = members,
                bills = bills,
                participantsByBill = participantsByBill,
                settlements = settlements
            )

            val simplifiedDebts = BalanceCalculator.calculateSimplifiedDebts(memberBalances)
            val totalExpenses = bills.sumOf { it.totalAmount }

            GroupDetailSummary(
                groupId = group.id,
                name = group.name,
                description = group.description,
                category = group.category,
                totalExpenses = totalExpenses,
                memberBalances = memberBalances,
                simplifiedDebts = simplifiedDebts
            )
        }
    }

    suspend fun createGroup(name: String, description: String, category: String, members: List<MemberEntity>): Long {
        val groupId = database.groupDao().insertGroup(
            GroupEntity(name = name, description = description, category = category)
        )
        val memberEntities = members.map { it.copy(groupId = groupId) }
        database.memberDao().insertMembers(memberEntities)
        return groupId
    }

    suspend fun addMemberToGroup(groupId: Long, name: String, upiId: String): Long {
        return database.memberDao().insertMember(
            MemberEntity(groupId = groupId, name = name, upiId = upiId)
        )
    }

    suspend fun addBill(
        groupId: Long,
        title: String,
        totalAmount: Double,
        paidByMemberId: Long,
        splitType: String,
        category: String,
        participantShares: Map<Long, Double> // memberId -> owedAmount
    ): Long {
        val bill = BillEntity(
            groupId = groupId,
            title = title,
            totalAmount = totalAmount,
            paidByMemberId = paidByMemberId,
            splitType = splitType,
            category = category
        )

        val participants = participantShares.map { (memberId, owedAmount) ->
            BillParticipantEntity(
                billId = 0,
                memberId = memberId,
                owedAmount = owedAmount
            )
        }

        return database.billDao().insertBillWithParticipants(bill, participants)
    }

    suspend fun recordSettlement(
        groupId: Long,
        payerMemberId: Long,
        payeeMemberId: Long,
        amount: Double,
        transactionRef: String = "UPI Payment"
    ): Long {
        return database.settlementDao().insertSettlement(
            SettlementEntity(
                groupId = groupId,
                payerMemberId = payerMemberId,
                payeeMemberId = payeeMemberId,
                amount = amount,
                transactionRef = transactionRef
            )
        )
    }

    suspend fun deleteGroup(groupId: Long) {
        database.groupDao().deleteGroup(groupId)
    }

    suspend fun deleteBill(billId: Long) {
        database.billDao().deleteBill(billId)
    }
}
