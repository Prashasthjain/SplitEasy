package com.example.spliteasy.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.spliteasy.data.local.entity.BillEntity
import com.example.spliteasy.data.local.entity.BillParticipantEntity
import com.example.spliteasy.data.local.entity.GroupEntity
import com.example.spliteasy.data.local.entity.MemberEntity
import com.example.spliteasy.data.local.entity.SettlementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupDao {
    @Query("SELECT * FROM `groups` ORDER BY createdDate DESC")
    fun getAllGroupsFlow(): Flow<List<GroupEntity>>

    @Query("SELECT * FROM `groups` WHERE id = :groupId")
    suspend fun getGroupById(groupId: Long): GroupEntity?

    @Query("SELECT * FROM `groups` WHERE id = :groupId")
    fun getGroupFlowById(groupId: Long): Flow<GroupEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GroupEntity): Long

    @Query("DELETE FROM `groups` WHERE id = :groupId")
    suspend fun deleteGroup(groupId: Long)
}

@Dao
interface MemberDao {
    @Query("SELECT * FROM members WHERE groupId = :groupId ORDER BY name ASC")
    fun getMembersByGroupFlow(groupId: Long): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE groupId = :groupId ORDER BY name ASC")
    suspend fun getMembersByGroup(groupId: Long): List<MemberEntity>

    @Query("SELECT * FROM members WHERE id = :memberId")
    suspend fun getMemberById(memberId: Long): MemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<MemberEntity>): List<Long>

    @Query("DELETE FROM members WHERE id = :memberId")
    suspend fun deleteMember(memberId: Long)
}

data class BillWithParticipants(
    val bill: BillEntity,
    val paidByMemberName: String,
    val participants: List<ParticipantWithMemberInfo>
)

data class ParticipantWithMemberInfo(
    val participantId: Long,
    val memberId: Long,
    val memberName: String,
    val memberUpiId: String,
    val owedAmount: Double
)

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE groupId = :groupId ORDER BY date DESC")
    fun getBillsByGroupFlow(groupId: Long): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE groupId = :groupId ORDER BY date DESC")
    suspend fun getBillsByGroup(groupId: Long): List<BillEntity>

    @Query("SELECT * FROM bill_participants WHERE billId = :billId")
    suspend fun getParticipantsForBill(billId: Long): List<BillParticipantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParticipants(participants: List<BillParticipantEntity>)

    @Transaction
    suspend fun insertBillWithParticipants(
        bill: BillEntity,
        participants: List<BillParticipantEntity>
    ): Long {
        val billId = insertBill(bill)
        val updatedParticipants = participants.map { it.copy(billId = billId) }
        insertParticipants(updatedParticipants)
        return billId
    }

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBill(billId: Long)
}

@Dao
interface SettlementDao {
    @Query("SELECT * FROM settlements WHERE groupId = :groupId ORDER BY date DESC")
    fun getSettlementsByGroupFlow(groupId: Long): Flow<List<SettlementEntity>>

    @Query("SELECT * FROM settlements WHERE groupId = :groupId ORDER BY date DESC")
    suspend fun getSettlementsByGroup(groupId: Long): List<SettlementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettlement(settlement: SettlementEntity): Long
}
