package com.example.spliteasy.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.spliteasy.ui.components.AddBillDialog
import com.example.spliteasy.ui.components.AddMemberDialog
import com.example.spliteasy.ui.components.BalanceOverviewSection
import com.example.spliteasy.ui.components.BillsSection
import com.example.spliteasy.ui.components.CreateGroupDialog
import com.example.spliteasy.ui.components.GroupSelectorBar
import com.example.spliteasy.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val groups by viewModel.groups.collectAsState()
    val selectedGroup by viewModel.selectedGroup.collectAsState()
    val groupSummary by viewModel.groupSummary.collectAsState()
    val members by viewModel.members.collectAsState()
    val bills by viewModel.bills.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    var showAddBillDialog by remember { mutableStateOf(false) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showAddMemberDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "SplitEasy ⚡",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = selectedGroup?.let { "${it.name} • ${it.category}" } ?: "Select or create a group",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                },
                actions = {
                    if (selectedGroup != null) {
                        IconButton(onClick = { viewModel.deleteCurrentGroup() }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Group",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (selectedGroup != null && members.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showAddBillDialog = true },
                    icon = { Icon(imageVector = Icons.Default.Add, contentDescription = null) },
                    text = { Text("Split Bill") },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Group Selection Header
            GroupSelectorBar(
                groups = groups,
                selectedGroupId = selectedGroup?.id,
                onGroupSelected = { viewModel.selectGroup(it) },
                onCreateGroupClick = { showCreateGroupDialog = true }
            )

            if (selectedGroup == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No groups available. Tap '+' to create a group!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Navigation Tabs
                PrimaryTabRow(
                    selectedTabIndex = selectedTabIndex,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = { Text("Balances & UPI") },
                        icon = { Icon(imageVector = Icons.Default.SwapHoriz, contentDescription = null) }
                    )

                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = { Text("Bills (${bills.size})") },
                        icon = { Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null) }
                    )
                }

                // Scrollable Content area
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (selectedTabIndex) {
                        0 -> BalanceOverviewSection(
                            summary = groupSummary,
                            onAddMemberClick = { showAddMemberDialog = true },
                            onSettleDebt = { debtorId, creditorId, amount ->
                                viewModel.recordSettlement(
                                    payerMemberId = debtorId,
                                    payeeMemberId = creditorId,
                                    amount = amount
                                )
                            }
                        )
                        1 -> BillsSection(
                            bills = bills,
                            members = members,
                            onDeleteBill = { viewModel.deleteBill(it) }
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddBillDialog) {
        AddBillDialog(
            members = members,
            onDismiss = { showAddBillDialog = false },
            onAddBill = { title, totalAmount, paidByMemberId, splitType, category, participantShares ->
                viewModel.addBill(
                    title = title,
                    totalAmount = totalAmount,
                    paidByMemberId = paidByMemberId,
                    splitType = splitType,
                    category = category,
                    participantShares = participantShares
                )
            }
        )
    }

    if (showCreateGroupDialog) {
        CreateGroupDialog(
            onDismiss = { showCreateGroupDialog = false },
            onCreateGroup = { name, description, category, membersWithUpi ->
                viewModel.createGroup(name, description, category, membersWithUpi)
            }
        )
    }

    if (showAddMemberDialog) {
        AddMemberDialog(
            onDismiss = { showAddMemberDialog = false },
            onAddMember = { name, upiId ->
                viewModel.addMember(name, upiId)
            }
        )
    }
}
