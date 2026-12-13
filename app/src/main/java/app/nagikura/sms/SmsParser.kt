// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.sms

import app.nagikura.date.JalaliDate
import app.nagikura.finance.Money
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** A draft transaction parsed from a bank SMS. Nothing is saved automatically. */
data class ParsedSms(
    val bank: String,
    val type: String,
    val amountMinor: Long,
    val currency: String,
    val accountHint: String?,
    val balanceMinor: Long?,
    val date: LocalDate,
)

interface SmsParser {
    val bank: String
    fun matches(sender: String, normalizedBody: String): Boolean
    fun parse(sender: String, body: String, receivedAtMillis: Long): ParsedSms?
}

object SmsNormalization {
    /** Persian/Arabic digits and letters, separators and spacing folded to one form. */
    fun normalize(text: String): String = Money.normalizeDigits(text)
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace('٬', ',')
        .replace("‌", " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    /** Amount in rials from a number plus its unit word; toman counts ten rials. */
    fun amountToRials(numberText: String, unit: String?): Long? {
        val digits = numberText.replace(",", "").replace(" ", "")
        val value = digits.toLongOrNull() ?: return null
        return if (unit != null && (unit.contains("تومان") || unit.lowercase() == "toman")) {
            value * 10
        } else {
            value
        }
    }
}

/**
 * Shared Iranian bank format handling: deposit/withdrawal keywords, مبلغ amount,
 * موجودی balance, Jalali dates and masked account hints. Bank parsers differ only
 * in how they recognize their sender or signature line.
 */
abstract class IranianBankParser(override val bank: String) : SmsParser {

    override fun parse(sender: String, body: String, receivedAtMillis: Long): ParsedSms? {
        return try {
            val text = SmsNormalization.normalize(body)
            if (!matches(sender, text)) return null
            val type = detectType(text) ?: return null
            val amount = extractAmount(text) ?: return null
            if (amount <= 0) return null
            ParsedSms(
                bank = bank,
                type = type,
                amountMinor = amount,
                currency = "IRR",
                accountHint = extractAccountHint(text),
                balanceMinor = extractBalance(text),
                date = extractDate(text) ?: receivedDate(receivedAtMillis),
            )
        } catch (e: Exception) {
            // Parsers never crash on unexpected text.
            null
        }
    }

    private fun detectType(text: String): String? {
        val lower = text.lowercase()
        val incomeWords = listOf(
            "واریز", "بستانکار", "افزایش موجودی",
            "deposit", "credit", "received",
        )
        val expenseWords = listOf(
            "برداشت", "خرید", "پرداخت", "بدهکار", "کاهش موجودی", "انتقال از",
            "withdrawal", "purchase", "payment", "debit",
        )
        val incomeAt = incomeWords.map { text.indexOf(it) }.filter { it >= 0 }.minOrNull()
            ?: incomeWords.map { lower.indexOf(it) }.filter { it >= 0 }.minOrNull()
        val expenseAt = expenseWords.map { text.indexOf(it) }.filter { it >= 0 }.minOrNull()
            ?: expenseWords.map { lower.indexOf(it) }.filter { it >= 0 }.minOrNull()
        return when {
            incomeAt == null && expenseAt == null -> null
            expenseAt == null -> "INCOME"
            incomeAt == null -> "EXPENSE"
            incomeAt < expenseAt -> "INCOME"
            else -> "EXPENSE"
        }
    }

    private fun extractAmount(text: String): Long? {
        val labelled = Regex(
            "(?:مبلغ|amount)[:\\s]*([0-9][0-9,]*)\\s*(ریال|تومان|irr|toman)?",
            RegexOption.IGNORE_CASE,
        ).find(text)
        if (labelled != null) {
            return SmsNormalization.amountToRials(
                labelled.groupValues[1],
                labelled.groupValues.getOrNull(2),
            )
        }
        val withUnit = Regex(
            "([0-9][0-9,]*)\\s*(ریال|تومان)",
        ).find(text) ?: return null
        return SmsNormalization.amountToRials(withUnit.groupValues[1], withUnit.groupValues[2])
    }

    private fun extractBalance(text: String): Long? {
        val match = Regex(
            "(?:موجودی|مانده|balance)[:\\s]*([0-9][0-9,]*)\\s*(ریال|تومان|irr|toman)?",
            RegexOption.IGNORE_CASE,
        ).find(text) ?: return null
        return SmsNormalization.amountToRials(
            match.groupValues[1],
            match.groupValues.getOrNull(2),
        )
    }

    private fun extractAccountHint(text: String): String? {
        val masked = Regex("(\\*{2,}[0-9]{3,4}|[0-9]{4}\\*{2,})").find(text)
        if (masked != null) return masked.groupValues[1]
        val account = Regex("(?:حساب|کارت|account|card)[:\\s]*([0-9][0-9\\-]{3,})")
            .find(text) ?: return null
        return account.groupValues[1].takeLast(4)
    }

    private fun extractDate(text: String): LocalDate? {
        val jalali = Regex("(1[34][0-9]{2})[/\\-]([0-9]{1,2})[/\\-]([0-9]{1,2})")
            .find(text)
        if (jalali != null) {
            return try {
                JalaliDate(
                    jalali.groupValues[1].toInt(),
                    jalali.groupValues[2].toInt(),
                    jalali.groupValues[3].toInt(),
                ).toGregorian()
            } catch (e: IllegalArgumentException) {
                null
            }
        }
        val gregorian = Regex("(20[0-9]{2})[/\\-]([0-9]{1,2})[/\\-]([0-9]{1,2})")
            .find(text) ?: return null
        return try {
            LocalDate.of(
                gregorian.groupValues[1].toInt(),
                gregorian.groupValues[2].toInt(),
                gregorian.groupValues[3].toInt(),
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun receivedDate(receivedAtMillis: Long): LocalDate =
        Instant.ofEpochMilli(receivedAtMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
}

class NamedBankParser(
    bank: String,
    private val senderHints: List<String>,
    private val bodyHints: List<String>,
) : IranianBankParser(bank) {
    override fun matches(sender: String, normalizedBody: String): Boolean {
        val senderLower = sender.lowercase()
        val bodyLower = normalizedBody.lowercase()
        return senderHints.any { senderLower.contains(it.lowercase()) } ||
            bodyHints.any { normalizedBody.contains(it) || bodyLower.contains(it.lowercase()) }
    }
}

/** Registry of bank parsers. Unknown formats return null ('not parsed'). */
object SmsParsers {
    val all: List<SmsParser> = listOf(
        NamedBankParser("Mellat", listOf("mellat", "610433"), listOf("بانک ملت", "ملت")),
        NamedBankParser("Melli", listOf("melli", "603799"), listOf("بانک ملی", "ملی ایران")),
        NamedBankParser("Saderat", listOf("saderat", "603769"), listOf("بانک صادرات", "صادرات")),
        NamedBankParser("Tejarat", listOf("tejarat", "627353"), listOf("بانک تجارت", "تجارت")),
        NamedBankParser("Sepah", listOf("sepah", "589210"), listOf("بانک سپه", "سپه")),
        NamedBankParser("Parsian", listOf("parsian", "622106"), listOf("بانک پارسیان", "پارسیان")),
        NamedBankParser(
            "Pasargad",
            listOf("pasargad", "502229"),
            listOf("بانک پاسارگاد", "پاسارگاد"),
        ),
        NamedBankParser("Ayandeh", listOf("ayandeh", "636214"), listOf("بانک آینده", "آینده")),
        NamedBankParser("Shahr", listOf("shahr", "504706"), listOf("بانک شهر")),
        NamedBankParser("Resalat", listOf("resalat", "504172"), listOf("بانک رسالت", "رسالت")),
        NamedBankParser(
            "Keshavarzi",
            listOf("keshavarzi", "603770"),
            listOf("بانک کشاورزی", "کشاورزی"),
        ),
        NamedBankParser("Maskan", listOf("maskan", "628023"), listOf("بانک مسکن", "مسکن")),
        NamedBankParser("Saman", listOf("saman", "621986"), listOf("بانک سامان", "سامان")),
        NamedBankParser(
            "Eghtesad Novin",
            listOf("enbank", "627412"),
            listOf("اقتصاد نوین"),
        ),
        NamedBankParser(
            "Karafarin",
            listOf("karafarin", "627488"),
            listOf("بانک کارآفرین", "کارآفرین"),
        ),
        NamedBankParser("Dey", listOf("dey", "502938"), listOf("بانک دی")),
        NamedBankParser("Iran Zamin", listOf("izbank", "505785"), listOf("ایران زمین")),
        NamedBankParser(
            "Mehr Iran",
            listOf("mehriran", "606373"),
            listOf("مهر ایران", "قرض الحسنه مهر"),
        ),
        NamedBankParser("Refah", listOf("refah", "589463"), listOf("بانک رفاه", "رفاه کارگران")),
        NamedBankParser("Post Bank", listOf("postbank", "627760"), listOf("پست بانک")),
        NamedBankParser(
            "Gardeshgari",
            listOf("tourism", "505416"),
            listOf("بانک گردشگری", "گردشگری"),
        ),
        NamedBankParser("Tosee Taavon", listOf("ttbank", "502908"), listOf("توسعه تعاون")),
        NamedBankParser("Sanat Madan", listOf("bim", "627961"), listOf("صنعت و معدن")),
        NamedBankParser("Sarmayeh", listOf("sarmayeh", "639607"), listOf("بانک سرمایه", "سرمایه")),
        NamedBankParser("Melal", listOf("melal", "606256"), listOf("موسسه ملل", "ملل")),
    )

    fun parse(sender: String, body: String, receivedAtMillis: Long): ParsedSms? {
        val normalized = SmsNormalization.normalize(body)
        return all.firstOrNull { it.matches(sender, normalized) }
            ?.parse(sender, body, receivedAtMillis)
    }

    /** Only messages from known bank senders or with a bank signature are parsed. */
    fun isKnownBankSender(sender: String, body: String): Boolean {
        val normalized = SmsNormalization.normalize(body)
        return all.any { it.matches(sender, normalized) }
    }

    /** Stable fingerprint for duplicate detection across receive and import. */
    fun fingerprint(sender: String, parsed: ParsedSms): String {
        val material = listOf(
            sender.lowercase(),
            parsed.bank,
            parsed.type,
            parsed.amountMinor.toString(),
            parsed.currency,
            parsed.date.toEpochDay().toString(),
            parsed.balanceMinor?.toString() ?: "",
            parsed.accountHint ?: "",
        ).joinToString("|")
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(material.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /** A draft looks like a duplicate when a matching transaction already exists. */
    fun looksDuplicate(
        parsed: ParsedSms,
        existing: List<Triple<String, Long, Long>>,
    ): Boolean = existing.any { (type, amount, epochDay) ->
        type == parsed.type && amount == parsed.amountMinor &&
            epochDay == parsed.date.toEpochDay()
    }
}
