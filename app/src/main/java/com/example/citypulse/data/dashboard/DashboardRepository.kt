package com.example.citypulse.data.dashboard

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Locale

class DashboardRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val surveys = db.collection("surveys")
    suspend fun loadGlobalDashboard(): DashboardData {
        // Ambil data 60 hari terakhir
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -60)
        val since = cal.time

        val snap = surveys
            .whereGreaterThan("createdAt", since)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val items = snap.documents.mapNotNull { d ->
            val rating = (d.getLong("rating") ?: 0L).toInt()
            val service = d.getString("service") ?: return@mapNotNull null
            val createdAt = d.getTimestamp("createdAt")?.toDate() ?: return@mapNotNull null
            SurveyLite(service = service, rating = rating, createdAtMillis = createdAt.time)
        }

        return compute(items)
    }
    suspend fun loadDashboard(uid: String): DashboardData {
        // Ambil data 60 hari terakhir (cukup untuk weekly + delta)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -60)
        val since = cal.time

        val snap = surveys
            .whereEqualTo("uid", uid)
            .whereGreaterThan("createdAt", since)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val items = snap.documents.mapNotNull { d ->
            val rating = (d.getLong("rating") ?: 0L).toInt()
            val service = d.getString("service") ?: return@mapNotNull null
            val createdAt = d.getTimestamp("createdAt")?.toDate() ?: return@mapNotNull null
            SurveyLite(service = service, rating = rating, createdAtMillis = createdAt.time)
        }

        return compute(items)
    }


    private data class SurveyLite(val service: String, val rating: Int, val createdAtMillis: Long)

    private fun compute(items: List<SurveyLite>): DashboardData {
        fun toScore(r: Int): Int = (r.coerceIn(1, 5) * 20)

        // ===== window 7 hari sekarang vs 7 hari sebelumnya =====
        val endNow = System.currentTimeMillis()
        val startNow = endNow - 7L * 24 * 60 * 60 * 1000

        val startPrev = startNow - 7L * 24 * 60 * 60 * 1000
        val endPrev = startNow

        val nowItems = items.filter { it.createdAtMillis in startNow..endNow }
        val prevItems = items.filter { it.createdAtMillis in startPrev..endPrev }

        fun avgScore(list: List<SurveyLite>): Int {
            if (list.isEmpty()) return 0
            return (list.sumOf { toScore(it.rating) } / list.size)
        }

        val overallNow = avgScore(nowItems)
        val overallPrev = avgScore(prevItems)

        // DELTA aman: kalau minggu lalu kosong → 0, dan clamp biar mirip mockup
        val overallDelta = safeDelta(overallNow, overallPrev)

        val weekBars = buildWeekBars(nowItems)
        val serviceScores = buildServiceScores(items)

        return DashboardData(
            overall = overallNow,
            overallDelta = overallDelta,
            weekBars = weekBars,
            serviceScores = serviceScores
        )
    }

    private fun buildWeekBars(nowItems: List<SurveyLite>): List<WeekBar> {
        fun toScore(r: Int): Int = (r.coerceIn(1, 5) * 20)

        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val sums = IntArray(7) { 0 }
        val counts = IntArray(7) { 0 }

        val cal = Calendar.getInstance(Locale.getDefault())

        nowItems.forEach { it ->
            cal.timeInMillis = it.createdAtMillis
            val dow = cal.get(Calendar.DAY_OF_WEEK)

            val idx = when (dow) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                else -> 6 // SUNDAY
            }

            sums[idx] += toScore(it.rating)
            counts[idx] += 1
        }

        return labels.mapIndexed { i, label ->
            val v = if (counts[i] == 0) 0 else (sums[i] / counts[i])
            WeekBar(label, v)
        }
    }

    private fun buildServiceScores(items: List<SurveyLite>): List<ServiceScore> {
        fun toScore(r: Int): Int = (r.coerceIn(1, 5) * 20)

        val endNow = System.currentTimeMillis()
        val start30 = endNow - 30L * 24 * 60 * 60 * 1000

        val startNow7 = endNow - 7L * 24 * 60 * 60 * 1000
        val startPrev7 = startNow7 - 7L * 24 * 60 * 60 * 1000
        val endPrev7 = startNow7

        val last30 = items.filter { it.createdAtMillis in start30..endNow }
        val now7 = items.filter { it.createdAtMillis in startNow7..endNow }
        val prev7 = items.filter { it.createdAtMillis in startPrev7..endPrev7 }

        fun avgByService(list: List<SurveyLite>): Map<String, Int> {
            val grouped = list.groupBy { it.service }
            return grouped.mapValues { (_, v) ->
                if (v.isEmpty()) 0 else (v.sumOf { toScore(it.rating) } / v.size)
            }
        }

        val score30 = avgByService(last30)
        val scoreNow7 = avgByService(now7)
        val scorePrev7 = avgByService(prev7)

        val services = score30.keys.toList().sorted()

        return services.map { s ->
            val score = score30[s] ?: 0
            val now = scoreNow7[s] ?: 0
            val prev = scorePrev7[s] ?: 0

            // DELTA aman + clamp
            val delta = safeDelta(now, prev)

            ServiceScore(service = s, score = score, delta = delta)
        }.sortedByDescending { it.score }
    }

    /**
     * Delta aman untuk UI:
     * - kalau prev = 0 (minggu lalu kosong), delta kita buat 0 agar tidak jadi +80 / +100
     * - clamp agar mirip mockup: -20..+20
     */
    private fun safeDelta(now: Int, prev: Int): Int {
        if (prev == 0) return 0
        return (now - prev).coerceIn(-20, 20)
    }
}
