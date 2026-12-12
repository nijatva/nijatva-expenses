package `in`.nijatva.expenses.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import `in`.nijatva.expenses.R
import `in`.nijatva.expenses.data.Expense
import `in`.nijatva.expenses.data.Expenses

@Composable
fun ExpensesScreen() {
    val context = LocalContext.current
    var adding by remember { mutableStateOf(false) }
    var version by remember { mutableStateOf(0) }

    val month = remember(version) { Expenses.thisMonth(context) }
    val total = remember(version) { Expenses.total(month) }
    val byCategory = remember(version) { Expenses.byCategory(month) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { adding = true }) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        },
    ) { inner ->
        Column(modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp)) {
            Text(
                text = stringResource(R.string.this_month),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
            Text(
                text = Expense(id = 0, paise = total, category = "").rupees(),
                style = MaterialTheme.typography.displayMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp),
            )

            if (byCategory.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    byCategory.take(3).forEach { (category, paise) ->
                        Text(
                            text = "$category ${Expense(0, paise, "").rupees()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            TextButton(
                enabled = month.isNotEmpty(),
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_TEXT, Expenses.csv(month))
                        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.export_subject))
                    }
                    runCatching { context.startActivity(Intent.createChooser(send, null)) }
                },
                modifier = Modifier.padding(vertical = 4.dp),
            ) { Text(stringResource(R.string.export_csv)) }

            if (month.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_expenses),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 24.dp),
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(month, key = { it.id }) { expense ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(expense.category, style = MaterialTheme.typography.bodyLarge)
                                if (expense.note.isNotBlank()) {
                                    Text(
                                        text = expense.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = expense.rupees(),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Monospace,
                            )
                            TextButton(onClick = {
                                Expenses.remove(context, expense.id)
                                version++
                            }) { Text(stringResource(R.string.delete)) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }

    if (adding) {
        AddExpenseDialog(
            onDismiss = { adding = false },
            onSave = { paise, category, note ->
                Expenses.add(context, Expense(id = System.currentTimeMillis(), paise = paise, category = category, note = note))
                adding = false
                version++
            },
        )
    }
}

@Composable
private fun AddExpenseDialog(onDismiss: () -> Unit, onSave: (Long, String, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Expenses.categories.first()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_expense)) },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { input ->
                        // digits and one dot, no second dot
                        val cleaned = input.filter { it.isDigit() || it == '.' }
                        if (cleaned.count { it == '.' } <= 1) amount = cleaned
                    },
                    singleLine = true,
                    label = { Text(stringResource(R.string.amount)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Expenses.categories.forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.note)) },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = toPaise(amount) > 0,
                onClick = { onSave(toPaise(amount), category, note.trim()) },
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** "12.5" -> 1250 paise. Parsed as a string so no Double ever touches the money. */
internal fun toPaise(text: String): Long {
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed == ".") return 0L
    val parts = trimmed.split(".")
    val rupees = parts[0].ifEmpty { "0" }.toLongOrNull() ?: return 0L
    val paisePart = parts.getOrNull(1)?.take(2)?.padEnd(2, '0') ?: "00"
    val paise = paisePart.toLongOrNull() ?: return 0L
    return rupees * 100 + paise
}
