package com.example.spliteasy.domain.model

data class MemberBalance(
    val memberId: Long,
    val name: String,
    val upiId: String,
    val totalPaid: Double,
    val totalShare: Double,
    val netBalance: Double // Positive = Owed money, Negative = Owes money
)

data class SimplifiedDebt(
    val debtorMemberId: Long,
    val debtorName: String,
    val debtorUpiId: String,
    val creditorMemberId: Long,
    val creditorName: String,
    val creditorUpiId: String,
    val amount: Double
)

data class GroupDetailSummary(
    val groupId: Long,
    val name: String,
    val description: String,
    val category: String,
    val totalExpenses: Double,
    val memberBalances: List<MemberBalance>,
    val simplifiedDebts: List<SimplifiedDebt>
)

enum class SplitMode {
    EQUAL,
    EXACT,
    PERCENTAGE
}
