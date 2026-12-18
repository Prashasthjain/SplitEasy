package com.example.spliteasy.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spliteasy.data.local.entity.MemberEntity
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBillDialog(
    members: List<MemberEntity>,
    onDismiss: () -> Unit,
    onAddBill: (
        title: String,
        totalAmount: Double,
        paidByMemberId: Long,
        splitType: String,
        category: String,
        participantShares: Map<Long, Double>
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var totalAmountStr by remember { mutableStateOf("") }
    var selectedPaidByMemberId by remember { mutableStateOf(members.firstOrNull()?.id ?: 0L) }
    var selectedCategory by remember { mutableStateOf("Food") }
    var splitType by remember { mutableStateOf("EQUAL") } // EQUAL, EXACT

    val selectedParticipants = remember { mutableStateMapOf<Long, Boolean>() }
    val customShares = remember { mutableStateMapOf<Long, String>() }

    androidx.compose.runtime.LaunchedEffect(members) {
        members.forEach { m ->
            selectedParticipants[m.id] = true
            customShares[m.id] = ""
        }
    }

    val categories = listOf("Food", "Accommodation", "Activities", "Travel", "Utilities", "General")
    var categoryExpanded by remember { mutableStateOf(false) }
    var paidByExpanded by remember { mutableStateOf(false) }

    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add New Bill",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMsg.isNotBlank()) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Bill Title (e.g. Dinner, Hotel)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = totalAmountStr,
                    onValueChange = { totalAmountStr = it },
                    label = { Text("Total Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Paid By Dropdown
                ExposedDropdownMenuBox(
                    expanded = paidByExpanded,
                    onExpandedChange = { paidByExpanded = !paidByExpanded }
                ) {
                    val currentPaidByName = members.find { it.id == selectedPaidByMemberId }?.name ?: "Select Member"
                    OutlinedTextField(
                        value = currentPaidByName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Paid By") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paidByExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = paidByExpanded,
                        onDismissRequest = { paidByExpanded = false }
                    ) {
                        members.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member.name) },
                                onClick = {
                                    selectedPaidByMemberId = member.id
                                    paidByExpanded = false
                                }
                            )
                        }
                    }
                }

                // Category Dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    selectedCategory = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Split Type Selector
                Text(
                    text = "Split Type:",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = splitType == "EQUAL",
                        onClick = { splitType = "EQUAL" }
                    )
                    Text(
                        text = "Split Equally",
                        modifier = Modifier
                            .clickable { splitType = "EQUAL" }
                            .padding(end = 16.dp)
                    )

                    RadioButton(
                        selected = splitType == "EXACT",
                        onClick = { splitType = "EXACT" }
                    )
                    Text(
                        text = "Exact Amounts",
                        modifier = Modifier.clickable { splitType = "EXACT" }
                    )
                }

                // Participants selection
                Text(
                    text = "Split With:",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )

                val totalAmount = totalAmountStr.toDoubleOrNull() ?: 0.0
                val activeCount = selectedParticipants.count { it.value }
                val perPersonShare = if (activeCount > 0) totalAmount / activeCount else 0.0

                members.forEach { member ->
                    val isChecked = selectedParticipants[member.id] ?: true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { selectedParticipants[member.id] = it }
                        )
                        Text(
                            text = member.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (splitType == "EQUAL" && isChecked) {
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%.2f", perPersonShare)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else if (splitType == "EXACT" && isChecked) {
                            OutlinedTextField(
                                value = customShares[member.id] ?: "",
                                onValueChange = { customShares[member.id] = it },
                                label = { Text("₹") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.width(100.dp),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMsg = "Please enter a bill title"
                        return@Button
                    }
                    val amount = totalAmountStr.toDoubleOrNull()
                    if (amount == null || amount <= 0) {
                        errorMsg = "Please enter a valid amount"
                        return@Button
                    }
                    if (selectedPaidByMemberId == 0L) {
                        errorMsg = "Please select who paid"
                        return@Button
                    }

                    val participantShares = mutableMapOf<Long, Double>()

                    if (splitType == "EQUAL") {
                        val activeMembers = members.filter { selectedParticipants[it.id] == true }
                        if (activeMembers.isEmpty()) {
                            errorMsg = "Select at least one participant"
                            return@Button
                        }
                        val share = amount / activeMembers.size
                        activeMembers.forEach { m -> participantShares[m.id] = share }
                    } else {
                        // EXACT
                        val activeMembers = members.filter { selectedParticipants[it.id] == true }
                        var sumExact = 0.0
                        for (m in activeMembers) {
                            val valStr = customShares[m.id] ?: "0"
                            val valDouble = valStr.toDoubleOrNull() ?: 0.0
                            participantShares[m.id] = valDouble
                            sumExact += valDouble
                        }
                        if (Math.abs(sumExact - amount) > 0.1) {
                            errorMsg = "Exact shares total (₹${String.format(Locale.getDefault(), "%.2f", sumExact)}) must equal bill total (₹${String.format(Locale.getDefault(), "%.2f", amount)})"
                            return@Button
                        }
                    }

                    onAddBill(
                        title,
                        amount,
                        selectedPaidByMemberId,
                        splitType,
                        selectedCategory,
                        participantShares
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Add Bill")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
