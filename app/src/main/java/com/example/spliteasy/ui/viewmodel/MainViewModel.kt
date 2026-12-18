package com.example.spliteasy.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spliteasy.data.local.AppDatabase
import com.example.spliteasy.data.local.entity.BillEntity
import com.example.spliteasy.data.local.entity.GroupEntity
import com.example.spliteasy.data.local.entity.MemberEntity
import com.example.spliteasy.data.local.entity.SettlementEntity
import com.example.spliteasy.data.repository.SplitRepository
import com.example.spliteasy.domain.model.GroupDetailSummary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SplitRepository

    val groups: StateFlow<List<GroupEntity>>

    private val _selectedGroupId = MutableStateFlow<Long?>(null)
    val selectedGroupId: StateFlow<Long?> = _selectedGroupId.asStateFlow()

    val selectedGroup: StateFlow<GroupEntity?>

    val groupSummary: StateFlow<GroupDetailSummary?>

    val members: StateFlow<List<MemberEntity>>

    val bills: StateFlow<List<BillEntity>>

    val settlements: StateFlow<List<SettlementEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SplitRepository(database)

        groups = repository.allGroups.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Select first group automatically when groups load
        viewModelScope.launch {
            groups.collect { list ->
                if (_selectedGroupId.value == null && list.isNotEmpty()) {
                    _selectedGroupId.value = list.first().id
                }
            }
        }

        selectedGroup = _selectedGroupId.flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getGroupFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        groupSummary = _selectedGroupId.flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getGroupSummaryFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        members = _selectedGroupId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getMembersFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        bills = _selectedGroupId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getBillsFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        settlements = _selectedGroupId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getSettlementsFlow(id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun selectGroup(groupId: Long) {
        _selectedGroupId.value = groupId
    }

    fun createGroup(
        name: String,
        description: String,
        category: String,
        memberNamesWithUpi: List<Pair<String, String>>
    ) {
        viewModelScope.launch {
            val members = memberNamesWithUpi.map { (memberName, upi) ->
                MemberEntity(groupId = 0, name = memberName, upiId = upi)
            }
            val newGroupId = repository.createGroup(
                name = name,
                description = description,
                category = category,
                members = members
            )
            _selectedGroupId.value = newGroupId
        }
    }

    fun addMember(name: String, upiId: String) {
        val groupId = _selectedGroupId.value ?: return
        viewModelScope.launch {
            repository.addMemberToGroup(groupId, name, upiId)
        }
    }

    fun addBill(
        title: String,
        totalAmount: Double,
        paidByMemberId: Long,
        splitType: String,
        category: String,
        participantShares: Map<Long, Double>
    ) {
        val groupId = _selectedGroupId.value ?: return
        viewModelScope.launch {
            repository.addBill(
                groupId = groupId,
                title = title,
                totalAmount = totalAmount,
                paidByMemberId = paidByMemberId,
                splitType = splitType,
                category = category,
                participantShares = participantShares
            )
        }
    }

    fun recordSettlement(
        payerMemberId: Long,
        payeeMemberId: Long,
        amount: Double,
        transactionRef: String = "UPI Payment"
    ) {
        val groupId = _selectedGroupId.value ?: return
        viewModelScope.launch {
            repository.recordSettlement(
                groupId = groupId,
                payerMemberId = payerMemberId,
                payeeMemberId = payeeMemberId,
                amount = amount,
                transactionRef = transactionRef
            )
        }
    }

    fun deleteBill(billId: Long) {
        viewModelScope.launch {
            repository.deleteBill(billId)
        }
    }

    fun deleteCurrentGroup() {
        val groupId = _selectedGroupId.value ?: return
        viewModelScope.launch {
            repository.deleteGroup(groupId)
            _selectedGroupId.value = null
        }
    }
}
