package `in`.nijatva.expenses.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

/** The ledger, as JSON in SharedPreferences. Small, rewritten on change, and easy to export. */
object Expenses {

    private const val FILE = "expenses"
    private const val KEY = "list"

    val categories = listOf("Food", "Travel", "Bills", "Shopping", "Health", "Other")

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun load(context: Context): List<Expense> {
        val raw = prefs(context).getString(KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val o = array.getJSONObject(i)
                    add(
                        Expense(
                            id = o.getLong("id"),
                            paise = o.getLong("paise"),
                            category = o.optString("category", "Other"),
                            note = o.optString("note", ""),
                            at = o.optLong("at", 0L),
                        )
                    )
                }
            }.sortedByDescending { it.at }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(context: Context, list: List<Expense>) {
        val array = JSONArray()
        list.forEach { e ->
            array.put(
                JSONObject()
                    .put("id", e.id)
                    .put("paise", e.paise)
                    .put("category", e.category)
                    .put("note", e.note)
                    .put("at", e.at)
            )
        }
        prefs(context).edit().putString(KEY, array.toString()).apply()
    }

    fun add(context: Context, expense: Expense) = save(context, load(context) + expense)

    fun remove(context: Context, id: Long) = save(context, load(context).filterNot { it.id == id })

    /** Everything in the current month, newest first. */
    fun thisMonth(context: Context): List<Expense> {
        val cal = Calendar.getInstance()
        val month = cal.get(Calendar.MONTH)
        val year = cal.get(Calendar.YEAR)
        return load(context).filter {
            val c = Calendar.getInstance().apply { timeInMillis = it.at }
            c.get(Calendar.MONTH) == month && c.get(Calendar.YEAR) == year
        }
    }

    fun total(list: List<Expense>): Long = list.sumOf { it.paise }

    /** Per category, biggest first — the only chart a list this size needs. */
    fun byCategory(list: List<Expense>): List<Pair<String, Long>> =
        list.groupBy { it.category }
            .map { (category, items) -> category to items.sumOf { it.paise } }
            .sortedByDescending { it.second }

    /** CSV for the share sheet: date, category, note, amount. */
    fun csv(list: List<Expense>): String {
        val header = "date,category,note,amount\n"
        val rows = list.joinToString("\n") { e ->
            val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                .format(java.util.Date(e.at))
            val note = e.note.replace("\"", "\"\"")
            "$date,${e.category},\"$note\",${e.paise / 100}.${(e.paise % 100).toString().padStart(2, '0')}"
        }
        return header + rows + "\n"
    }
}
