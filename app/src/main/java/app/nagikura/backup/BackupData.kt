// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.backup

import app.nagikura.data.local.AccountEntity
import app.nagikura.data.local.BudgetEntity
import app.nagikura.data.local.CategoryEntity
import app.nagikura.data.local.DebtEntity
import app.nagikura.data.local.FinanceDao
import app.nagikura.data.local.GoalEntity
import app.nagikura.data.local.PersonEntity
import app.nagikura.data.local.RecurringEntity
import app.nagikura.data.local.SmsDraftEntity
import app.nagikura.data.local.SplitExpenseEntity
import app.nagikura.data.local.SplitShareEntity
import app.nagikura.data.local.TransactionEntity
import org.json.JSONArray
import org.json.JSONObject

/** Serializes every finance table to JSON for the encrypted backup file. */
object BackupData {
    suspend fun exportJson(dao: FinanceDao): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("accounts", JSONArray(dao.allAccounts().map { it.toJson() }))
        root.put("categories", JSONArray(dao.allCategories().map { it.toJson() }))
        root.put("transactions", JSONArray(dao.allTransactions().map { it.toJson() }))
        root.put("budgets", JSONArray(dao.allBudgets().map { it.toJson() }))
        root.put("recurring", JSONArray(dao.allRecurring().map { it.toJson() }))
        root.put("goals", JSONArray(dao.allGoals().map { it.toJson() }))
        root.put("debts", JSONArray(dao.allDebts().map { it.toJson() }))
        root.put("people", JSONArray(dao.allPeople().map { it.toJson() }))
        root.put("splits", JSONArray(dao.allSplits().map { it.toJson() }))
        root.put("splitShares", JSONArray(dao.allSplitShares().map { it.toJson() }))
        root.put("smsDrafts", JSONArray(dao.allSmsDrafts().map { it.toJson() }))
        return root.toString()
    }

    /**
     * Restores a backup. Replace clears current data first; merge inserts with
     * remapped ids. Returns false and changes nothing on malformed input, because
     * parsing finishes before any write.
     */
    suspend fun restoreJson(dao: FinanceDao, json: String, replace: Boolean): Boolean {
        val parsed = try {
            parse(json)
        } catch (e: Exception) {
            return false
        }
        if (replace) {
            dao.clearSplitShares()
            dao.clearSplits()
            dao.clearSmsDrafts()
            dao.clearTransactions()
            dao.clearBudgets()
            dao.clearRecurring()
            dao.clearGoals()
            dao.clearDebts()
            dao.clearPeople()
            dao.clearCategories()
            dao.clearAccounts()
            dao.insertAccounts(parsed.accounts)
            dao.insertCategories(parsed.categories)
            dao.insertTransactions(parsed.transactions)
            dao.insertBudgets(parsed.budgets)
            dao.insertRecurringRules(parsed.recurring)
            dao.insertGoals(parsed.goals)
            dao.insertDebts(parsed.debts)
            dao.insertPeople(parsed.people)
            dao.insertSplits(parsed.splits)
            dao.insertSplitShares(parsed.splitShares)
            dao.insertSmsDrafts(parsed.smsDrafts)
        } else {
            val accountIds = parsed.accounts.associate { account ->
                account.id to dao.insertAccount(account.copy(id = 0))
            }
            val categoryIds = parsed.categories.associate { category ->
                category.id to dao.insertCategory(category.copy(id = 0))
            }
            val peopleIds = parsed.people.associate { person ->
                person.id to dao.insertPerson(person.copy(id = 0))
            }
            parsed.transactions.forEach { tx ->
                dao.insertTransaction(
                    tx.copy(
                        id = 0,
                        accountId = accountIds[tx.accountId] ?: return@forEach,
                        categoryId = tx.categoryId?.let { categoryIds[it] },
                        destinationAccountId = tx.destinationAccountId
                            ?.let { accountIds[it] },
                    ),
                )
            }
            parsed.budgets.forEach { budget ->
                val categoryId = categoryIds[budget.categoryId] ?: return@forEach
                dao.upsertBudget(budget.copy(id = 0, categoryId = categoryId))
            }
            parsed.recurring.forEach { rule ->
                val accountId = accountIds[rule.accountId] ?: return@forEach
                dao.insertRecurring(
                    rule.copy(
                        id = 0,
                        accountId = accountId,
                        categoryId = rule.categoryId?.let { categoryIds[it] },
                    ),
                )
            }
            parsed.goals.forEach { goal ->
                dao.insertGoal(
                    goal.copy(
                        id = 0,
                        accountId = goal.accountId?.let { accountIds[it] },
                    ),
                )
            }
            parsed.debts.forEach { dao.insertDebt(it.copy(id = 0)) }
            val splitIds = parsed.splits.associate { split ->
                val payer = peopleIds[split.payerPersonId]
                split.id to if (payer == null) {
                    -1L
                } else {
                    dao.insertSplit(split.copy(id = 0, payerPersonId = payer))
                }
            }
            parsed.splitShares.forEach { share ->
                val splitId = splitIds[share.splitId] ?: return@forEach
                val personId = peopleIds[share.personId] ?: return@forEach
                if (splitId > 0) {
                    dao.insertSplitShares(
                        listOf(
                            share.copy(id = 0, splitId = splitId, personId = personId),
                        ),
                    )
                }
            }
            dao.insertSmsDrafts(parsed.smsDrafts.map { it.copy(id = 0) })
        }
        return true
    }

    private data class Parsed(
        val accounts: List<AccountEntity>,
        val categories: List<CategoryEntity>,
        val transactions: List<TransactionEntity>,
        val budgets: List<BudgetEntity>,
        val recurring: List<RecurringEntity>,
        val goals: List<GoalEntity>,
        val debts: List<DebtEntity>,
        val people: List<PersonEntity>,
        val splits: List<SplitExpenseEntity>,
        val splitShares: List<SplitShareEntity>,
        val smsDrafts: List<SmsDraftEntity>,
    )

    private fun parse(json: String): Parsed {
        val root = JSONObject(json)
        require(root.optInt("version") == 1) { "Unknown backup version" }
        fun objects(name: String): List<JSONObject> {
            val array = root.optJSONArray(name) ?: return emptyList()
            return List(array.length()) { array.getJSONObject(it) }
        }
        return Parsed(
            accounts = objects("accounts").map {
                AccountEntity(
                    it.getLong("id"), it.getString("name"), it.getString("type"),
                    it.getString("currency"), it.getLong("opening"),
                    it.optBoolean("archived"),
                )
            },
            categories = objects("categories").map {
                CategoryEntity(
                    it.getLong("id"), it.optString("name"),
                    it.optString("nameKey").ifEmpty { null }, it.getString("kind"),
                    it.optString("icon").ifEmpty { null }, it.optInt("sort"),
                    it.optBoolean("archived"),
                )
            },
            transactions = objects("transactions").map {
                TransactionEntity(
                    it.getLong("id"), it.getString("type"), it.getLong("amount"),
                    it.getString("currency"), it.getLong("account"),
                    it.optLongOrNull("category"), it.optLongOrNull("destination"),
                    it.getLong("date"), it.optString("note"),
                )
            },
            budgets = objects("budgets").map {
                BudgetEntity(
                    it.getLong("id"), it.getLong("category"), it.getString("currency"),
                    it.getLong("limit"), it.getInt("startYear"), it.getInt("startMonth"),
                    it.getString("calendar"),
                )
            },
            recurring = objects("recurring").map {
                RecurringEntity(
                    it.getLong("id"), it.getString("name"), it.getString("type"),
                    it.getLong("amount"), it.getString("currency"), it.getLong("account"),
                    it.optLongOrNull("category"), it.getString("frequency"),
                    it.getLong("nextDue"), it.optLongOrNull("end"),
                    it.getString("calendar"), it.optBoolean("active", true),
                )
            },
            goals = objects("goals").map {
                GoalEntity(
                    it.getLong("id"), it.getString("name"), it.getLong("target"),
                    it.optLong("saved"), it.getString("currency"),
                    it.optLongOrNull("account"), it.optLongOrNull("targetDate"),
                )
            },
            debts = objects("debts").map {
                DebtEntity(
                    it.getLong("id"), it.getString("person"), it.getString("direction"),
                    it.getLong("amount"), it.optLong("paid"), it.getString("currency"),
                    it.getLong("start"), it.optInt("installmentCount"),
                    it.optLong("installmentAmount"), it.optInt("paidInstallments"),
                    it.getString("calendar"),
                )
            },
            people = objects("people").map {
                PersonEntity(it.getLong("id"), it.getString("name"))
            },
            splits = objects("splits").map {
                SplitExpenseEntity(
                    it.getLong("id"), it.getString("title"), it.getLong("total"),
                    it.getString("currency"), it.getLong("payer"), it.getLong("date"),
                    it.optBoolean("settled"),
                )
            },
            splitShares = objects("splitShares").map {
                SplitShareEntity(
                    it.getLong("id"), it.getLong("split"), it.getLong("person"),
                    it.getLong("share"), it.optBoolean("settled"),
                )
            },
            smsDrafts = objects("smsDrafts").map {
                SmsDraftEntity(
                    it.getLong("id"), it.getString("sender"), it.getString("bank"),
                    it.getString("type"), it.getLong("amount"), it.getString("currency"),
                    it.optString("hint").ifEmpty { null }, it.optLongOrNull("balance"),
                    it.getLong("date"), it.getLong("received"), it.getString("fingerprint"),
                    it.optBoolean("duplicate"),
                )
            },
        )
    }

    private fun JSONObject.optLongOrNull(name: String): Long? =
        if (has(name) && !isNull(name)) getLong(name) else null

    private fun AccountEntity.toJson() = JSONObject()
        .put("id", id).put("name", name).put("type", type).put("currency", currency)
        .put("opening", openingBalanceMinor).put("archived", archived)

    private fun CategoryEntity.toJson() = JSONObject()
        .put("id", id).put("name", name).put("nameKey", nameKey ?: "")
        .put("kind", kind).put("icon", iconName ?: "").put("sort", sortOrder)
        .put("archived", archived)

    private fun TransactionEntity.toJson() = JSONObject()
        .put("id", id).put("type", type).put("amount", amountMinor)
        .put("currency", currency).put("account", accountId)
        .put("category", categoryId ?: JSONObject.NULL)
        .put("destination", destinationAccountId ?: JSONObject.NULL)
        .put("date", dateEpochDay).put("note", note)

    private fun BudgetEntity.toJson() = JSONObject()
        .put("id", id).put("category", categoryId).put("currency", currency)
        .put("limit", monthlyLimitMinor).put("startYear", startYear)
        .put("startMonth", startMonth).put("calendar", calendar)

    private fun RecurringEntity.toJson() = JSONObject()
        .put("id", id).put("name", name).put("type", type).put("amount", amountMinor)
        .put("currency", currency).put("account", accountId)
        .put("category", categoryId ?: JSONObject.NULL)
        .put("frequency", frequency).put("nextDue", nextDueEpochDay)
        .put("end", endEpochDay ?: JSONObject.NULL).put("calendar", calendar)
        .put("active", active)

    private fun GoalEntity.toJson() = JSONObject()
        .put("id", id).put("name", name).put("target", targetMinor)
        .put("saved", savedMinor).put("currency", currency)
        .put("account", accountId ?: JSONObject.NULL)
        .put("targetDate", targetEpochDay ?: JSONObject.NULL)

    private fun DebtEntity.toJson() = JSONObject()
        .put("id", id).put("person", person).put("direction", direction)
        .put("amount", amountMinor).put("paid", paidMinor).put("currency", currency)
        .put("start", startEpochDay).put("installmentCount", installmentCount)
        .put("installmentAmount", installmentAmountMinor)
        .put("paidInstallments", paidInstallments).put("calendar", calendar)

    private fun PersonEntity.toJson() = JSONObject().put("id", id).put("name", name)

    private fun SplitExpenseEntity.toJson() = JSONObject()
        .put("id", id).put("title", title).put("total", totalMinor)
        .put("currency", currency).put("payer", payerPersonId).put("date", dateEpochDay)
        .put("settled", settled)

    private fun SplitShareEntity.toJson() = JSONObject()
        .put("id", id).put("split", splitId).put("person", personId)
        .put("share", shareMinor).put("settled", settled)

    private fun SmsDraftEntity.toJson() = JSONObject()
        .put("id", id).put("sender", sender).put("bank", bank).put("type", type)
        .put("amount", amountMinor).put("currency", currency)
        .put("hint", accountHint ?: "").put("balance", balanceMinor ?: JSONObject.NULL)
        .put("date", dateEpochDay).put("received", receivedAtMillis)
        .put("fingerprint", fingerprint).put("duplicate", duplicate)
}
