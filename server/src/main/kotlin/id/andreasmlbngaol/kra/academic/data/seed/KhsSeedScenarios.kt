package id.andreasmlbngaol.kra.academic.data.seed

import id.andreasmlbngaol.kra.core.enums.Grade
import id.andreasmlbngaol.kra.core.enums.SemesterType

/**
 * Staged KHS scenarios for the demo users, ported verbatim from the old project's
 * `seed/khs/User{1..5}Khs.kt`.
 *
 * User1: grade template, NIM 221401001-221401009.
 * User2: real KHS (a friend's), NIM 221401011-221401018.
 * User4: real KHS template, NIM 221401021-221401028.
 * User5: Mana, NIM 221401031-221401038.
 * User6: Hadi (real KHS transcript), NIM 221401041-221401049.
 * User7: Arin (real KHS transcript), NIM 231401001-231401007.
 * User8: Ira (real KHS transcript, cuti 2 semester), NIM 221401051-221401057.
 */

val user1Students = listOf(
    StagedStudent("221401001", "Doli - Sem 1", 1),
    StagedStudent("221401002", "Doli - Sem 2", 2),
    StagedStudent("221401003", "Doli - Sem 3", 3),
    StagedStudent("221401004", "Doli - Sem 4", 4),
    StagedStudent("221401005", "Doli - Sem 5", 5),
    StagedStudent("221401006", "Doli - Sem 6", 6),
    StagedStudent("221401007", "Doli - Sem 7", 7),
    StagedStudent("221401008", "Doli - Sem 8", 8),
    StagedStudent("221401009", "Doli - Sem 9", 9),
)

private val user1GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2022, SemesterType.GANJIL) to listOf(
        GradeEntry("USU1106", "B", Grade.A),
        GradeEntry("USU1108", "B", Grade.A),
        GradeEntry("ILK1105", "B", Grade.B),
        GradeEntry("ILK1106", "B", Grade.A),
        GradeEntry("ILK1108", "B", Grade.B),
        GradeEntry("ILK1109", "B", Grade.A),
        GradeEntry("ILK1110", "B", Grade.B_PLUS),
        GradeEntry("MTK1101", "B", Grade.A),
    ),
    Pair(2022, SemesterType.GENAP) to listOf(
        GradeEntry("USU1103", "A", Grade.A),
        GradeEntry("USU1109", "B", Grade.B_PLUS),
        GradeEntry("ILK1201", "B", Grade.B),
        GradeEntry("ILK1202", "B", Grade.A),
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1204", "B", Grade.A),
        GradeEntry("ILK1205", "B", Grade.A),
        GradeEntry("ILK1206", "B", Grade.A),
        GradeEntry("ILK1207", "B", Grade.B_PLUS),
    ),
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("MKWU31", "B", Grade.A),
        GradeEntry("MKWU32", "B", Grade.A),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK2105", "B", Grade.A),
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2107", "B", Grade.B_PLUS),
        GradeEntry("ILK2108", "B", Grade.A),
        GradeEntry("ILK2109", "B", Grade.B_PLUS),
        GradeEntry("ILK2110", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.D),
        GradeEntry("ILK3107", "A", Grade.B),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("MKWU41", "B", Grade.A),
        GradeEntry("ILK2203", "B", Grade.A),
        GradeEntry("ILK2204", "B", Grade.C_PLUS),
        GradeEntry("ILK2207", "B", Grade.B_PLUS),
        GradeEntry("ILK2208", "B", Grade.C_PLUS),
        GradeEntry("ILK2209", "B", Grade.A),
        GradeEntry("ILK2210", "B", Grade.A),
        GradeEntry("ILK2211", "B", Grade.B_PLUS),
        GradeEntry("ILK3203", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GANJIL) to listOf(
        GradeEntry("MKWU51", "B", Grade.A),
        GradeEntry("ILK3101", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.D),
        GradeEntry("ILK3103", "B", Grade.A),
        GradeEntry("ILK3104", "B", Grade.A),
        GradeEntry("ILK3105", "B", Grade.A),
        GradeEntry("ILK3106", "B", Grade.A),
        GradeEntry("ILK3108", "A", Grade.B),
        GradeEntry("ILK4103", "B", Grade.A),
        GradeEntry("ILK4104", "B", Grade.B_PLUS),
    ),
    Pair(2024, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3201", "B", Grade.A),
        GradeEntry("ILK3202", "B", Grade.B),
        GradeEntry("ILK3204", "B", Grade.B_PLUS),
        GradeEntry("ILK3205", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
        GradeEntry("ILK3211", "A", Grade.A),
    ),
    Pair(2025, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK3102", "B", Grade.B),
        GradeEntry("ILK4101", "B", Grade.A),
        GradeEntry("ILK4105", "B", Grade.A),
        GradeEntry("ILK4106", "B", Grade.A),
        GradeEntry("ILK4107", "B", Grade.B_PLUS),
        GradeEntry("ILK4110", "A", Grade.A),
        GradeEntry("ILK4202", "A", Grade.A),
    ),
    Pair(2025, SemesterType.GENAP) to listOf(
        GradeEntry("ILK4299", "A", Grade.T),
    )
)

fun user1KhsData(): List<KhsData> = buildStagedKhs(user1Students, user1GradesBySemester)

val user2Students = listOf(
    StagedStudent("221401011", "Darma - Sem 1", 1),
    StagedStudent("221401012", "Darma - Sem 2", 2),
    StagedStudent("221401013", "Darma - Sem 3", 3),
    StagedStudent("221401014", "Darma - Sem 4", 4),
    StagedStudent("221401015", "Darma - Sem 5", 5),
    StagedStudent("221401016", "Darma - Sem 6", 6),
    StagedStudent("221401017", "Darma - Sem 7", 7),
    StagedStudent("221401018", "Darma - Sem 8", 8),
)

private val user2GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2022, SemesterType.GANJIL) to listOf(
        GradeEntry("USU1106", "B", Grade.A),
        GradeEntry("ILK1109", "B", Grade.A),
        GradeEntry("USU1108", "B", Grade.A),
        GradeEntry("MTK1101", "B", Grade.B_PLUS),
        GradeEntry("ILK1110", "B", Grade.A),
        GradeEntry("ILK1105", "B", Grade.B),
        GradeEntry("ILK1106", "B", Grade.C_PLUS),
        GradeEntry("ILK1108", "B", Grade.C),
    ),
    Pair(2022, SemesterType.GENAP) to listOf(
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1202", "B", Grade.A),
        GradeEntry("ILK1201", "B", Grade.B_PLUS),
        GradeEntry("ILK1205", "B", Grade.A),
        GradeEntry("ILK1207", "B", Grade.A),
        GradeEntry("ILK1204", "B", Grade.A),
        GradeEntry("ILK1206", "B", Grade.A),
        GradeEntry("USU1103", "A", Grade.B_PLUS),
        GradeEntry("USU1109", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2108", "B", Grade.A),
        GradeEntry("ILK2109", "B", Grade.B_PLUS),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.B_PLUS),
        GradeEntry("ILK3107", "A", Grade.B),
        GradeEntry("ILK2110", "B", Grade.A),
        GradeEntry("ILK2105", "B", Grade.A),
        GradeEntry("ILK2107", "B", Grade.B_PLUS),
        GradeEntry("MKWU31", "B", Grade.A),
        GradeEntry("MKWU32", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3203", "A", Grade.B_PLUS),
        GradeEntry("ILK2203", "B", Grade.A),
        GradeEntry("ILK2210", "B", Grade.A),
        GradeEntry("ILK2211", "B", Grade.B),
        GradeEntry("ILK2208", "B", Grade.C),
        GradeEntry("ILK2207", "B", Grade.B_PLUS),
        GradeEntry("ILK2209", "B", Grade.A),
        GradeEntry("ILK3204", "A", Grade.A),
        GradeEntry("ILK2204", "B", Grade.B),
        GradeEntry("MKWU41", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK4103", "B", Grade.A),
        GradeEntry("ILK4104", "B", Grade.A),
        GradeEntry("ILK4101", "B", Grade.A),
        GradeEntry("ILK3101", "B", Grade.A),
        GradeEntry("ILK3105", "B", Grade.B_PLUS),
        GradeEntry("ILK3106", "B", Grade.A),
        GradeEntry("ILK3103", "B", Grade.A),
        GradeEntry("ILK3104", "B", Grade.A),
        GradeEntry("ILK3110", "A", Grade.A),
        GradeEntry("MKWU51", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
        GradeEntry("ILK3201", "B", Grade.A),
        GradeEntry("ILK3202", "B", Grade.A),
        GradeEntry("ILK3205", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
        GradeEntry("ILK3209", "A", Grade.A),
    ),
    Pair(2025, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK4107", "B", Grade.B_PLUS),
        GradeEntry("ILK4105", "B", Grade.A),
        GradeEntry("ILK4106", "B", Grade.A),
        GradeEntry("ILK4202", "A", Grade.A),
        GradeEntry("ILK4299", "A", Grade.T),
        GradeEntry("ILK4109", "A", Grade.A),
    ),
)

fun user2KhsData(): List<KhsData> = buildStagedKhs(user2Students, user2GradesBySemester)

val user4Students = listOf(
    StagedStudent("221401021", "Via - Sem 1", 1),
    StagedStudent("221401022", "Via - Sem 2", 2),
    StagedStudent("221401023", "Via - Sem 3", 3),
    StagedStudent("221401024", "Via - Sem 4", 4),
    StagedStudent("221401025", "Via - Sem 5", 5),
    StagedStudent("221401026", "Via - Sem 6", 6),
    StagedStudent("221401027", "Via - Sem 7", 7),
    StagedStudent("221401028", "Via - Sem 8", 8),
)

private val user4GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2022, SemesterType.GANJIL) to listOf(
        GradeEntry("USU1106", "B", Grade.B_PLUS),
        GradeEntry("ILK1109", "B", Grade.A),
        GradeEntry("USU1108", "B", Grade.A),
        GradeEntry("MTK1101", "B", Grade.B),
        GradeEntry("ILK1110", "B", Grade.B_PLUS),
        GradeEntry("ILK1105", "B", Grade.C),
        GradeEntry("ILK1106", "B", Grade.A),
        GradeEntry("ILK1108", "B", Grade.C_PLUS),
    ),
    Pair(2022, SemesterType.GENAP) to listOf(
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1202", "B", Grade.B_PLUS),
        GradeEntry("ILK1201", "B", Grade.B_PLUS),
        GradeEntry("ILK1205", "B", Grade.B_PLUS),
        GradeEntry("ILK1207", "B", Grade.B_PLUS),
        GradeEntry("ILK1204", "B", Grade.B_PLUS),
        GradeEntry("ILK1206", "B", Grade.B),
        GradeEntry("USU1101", "A", Grade.A),
        GradeEntry("USU1109", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2108", "B", Grade.A),
        GradeEntry("ILK2109", "B", Grade.B),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.B),
        GradeEntry("ILK3107", "B", Grade.B),
        GradeEntry("ILK2110", "B", Grade.A),
        GradeEntry("ILK2105", "B", Grade.A),
        GradeEntry("ILK2107", "B", Grade.B_PLUS),
        GradeEntry("MKWU31", "B", Grade.A),
        GradeEntry("MKWU32", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3203", "B", Grade.B_PLUS),
        GradeEntry("ILK2203", "B", Grade.A),
        GradeEntry("ILK2210", "B", Grade.A),
        GradeEntry("ILK2211", "B", Grade.B_PLUS),
        GradeEntry("ILK2208", "B", Grade.D),
        GradeEntry("ILK2207", "B", Grade.B_PLUS),
        GradeEntry("ILK2209", "B", Grade.A),
        GradeEntry("ILK3204", "B", Grade.E),
        GradeEntry("ILK2204", "B", Grade.C_PLUS),
        GradeEntry("MKWU41", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK4103", "B", Grade.A),
        GradeEntry("ILK4101", "B", Grade.A),
        GradeEntry("ILK4106", "B", Grade.A),
        GradeEntry("ILK3101", "B", Grade.A),
        GradeEntry("ILK3105", "B", Grade.B_PLUS),
        GradeEntry("ILK3106", "B", Grade.B_PLUS),
        GradeEntry("ILK3103", "B", Grade.A),
        GradeEntry("ILK3104", "B", Grade.B_PLUS),
        GradeEntry("ILK3109", "A", Grade.B_PLUS),
        GradeEntry("MKWU51", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
        GradeEntry("ILK3204", "B", Grade.A),
        GradeEntry("ILK3201", "B", Grade.A),
        GradeEntry("ILK3202", "B", Grade.B_PLUS),
        GradeEntry("ILK3205", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
        GradeEntry("ILK3211", "A", Grade.B_PLUS),
        GradeEntry("ILK2208", "B", Grade.C_PLUS),
    ),
    Pair(2025, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK4107", "B", Grade.B_PLUS),
        GradeEntry("ILK4105", "B", Grade.A),
        GradeEntry("ILK4104", "B", Grade.A),
        GradeEntry("ILK4202", "A", Grade.A),
        GradeEntry("ILK4299", "A", Grade.T),
        GradeEntry("ILK4109", "A", Grade.B_PLUS),
    ),
)

fun user4KhsData(): List<KhsData> = buildStagedKhs(user4Students, user4GradesBySemester)

val user5Students = listOf(
    StagedStudent("221401031", "Mana - Sem 1", 1),
    StagedStudent("221401032", "Mana - Sem 2", 2),
    StagedStudent("221401033", "Mana - Sem 3", 3),
    StagedStudent("221401034", "Mana - Sem 4", 4),
    StagedStudent("221401035", "Mana - Sem 5", 5),
    StagedStudent("221401036", "Mana - Sem 6", 6),
    StagedStudent("221401037", "Mana - Sem 7", 7),
    StagedStudent("221401038", "Mana - Sem 8", 8),
)

private val user5GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2022, SemesterType.GANJIL) to listOf(
        GradeEntry("USU1106", "B", Grade.A),
        GradeEntry("USU1108", "B", Grade.A),
        GradeEntry("ILK1105", "B", Grade.A),
        GradeEntry("ILK1106", "B", Grade.A),
        GradeEntry("ILK1108", "B", Grade.A),
        GradeEntry("ILK1109", "B", Grade.A),
        GradeEntry("ILK1110", "B", Grade.A),
        GradeEntry("MTK1101", "B", Grade.A)
    ),
    Pair(2022, SemesterType.GENAP) to listOf(
        GradeEntry("USU1103", "A", Grade.A),
        GradeEntry("USU1109", "B", Grade.A),
        GradeEntry("ILK1201", "B", Grade.A),
        GradeEntry("ILK1202", "B", Grade.A),
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1204", "B", Grade.A),
        GradeEntry("ILK1205", "B", Grade.A),
        GradeEntry("ILK1206", "B", Grade.A),
        GradeEntry("ILK1207", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("MKWU31", "B", Grade.B_PLUS),
        GradeEntry("MKWU32", "B", Grade.A),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK2105", "B", Grade.A),
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2107", "B", Grade.A),
        GradeEntry("ILK2108", "B", Grade.A),
        GradeEntry("ILK2109", "B", Grade.B_PLUS),
        GradeEntry("ILK2110", "B", Grade.B_PLUS),
        GradeEntry("ILK3102", "B", Grade.A),
        GradeEntry("ILK3107", "A", Grade.B_PLUS),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("MKWU41", "B", Grade.E),
        GradeEntry("ILK2203", "B", Grade.E),
        GradeEntry("ILK2204", "B", Grade.E),
        GradeEntry("ILK2207", "B", Grade.D),
        GradeEntry("ILK2208", "B", Grade.E),
        GradeEntry("ILK2209", "B", Grade.E),
        GradeEntry("ILK2210", "B", Grade.E),
        GradeEntry("ILK2211", "B", Grade.E),
        GradeEntry("ILK3205", "B", Grade.E),
    ),
    Pair(2024, SemesterType.GENAP) to listOf(
        GradeEntry("MKWU51", "B", Grade.B_PLUS),
        GradeEntry("ILK2203", "B", Grade.A),
        GradeEntry("ILK2204", "B", Grade.A),
        GradeEntry("ILK2208", "B", Grade.A),
        GradeEntry("ILK2209", "B", Grade.A),
        GradeEntry("ILK2210", "B", Grade.B_PLUS),
        GradeEntry("ILK2211", "A", Grade.A),
    ),
    Pair(2025, SemesterType.GANJIL) to listOf(
        GradeEntry("MKWU51", "A", Grade.A),
        GradeEntry("ILK3101", "B", Grade.E),
        GradeEntry("ILK3103", "B", Grade.C),
        GradeEntry("ILK3104", "B", Grade.A),
        GradeEntry("ILK3105", "B", Grade.A),
        GradeEntry("ILK3106", "B", Grade.A),
        GradeEntry("ILK3109", "A", Grade.A),
        GradeEntry("ILK4101", "B", Grade.B_PLUS),
        GradeEntry("ILK4103", "B", Grade.A),
        GradeEntry("ILK4104", "B", Grade.A),
    ),
    Pair(2025, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3201", "B", Grade.A),
        GradeEntry("ILK3202", "A", Grade.A),
        GradeEntry("ILK3203", "B", Grade.A),
        GradeEntry("ILK3204", "B", Grade.A),
        GradeEntry("ILK3205", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
        GradeEntry("ILK3210", "A", Grade.A),
    )
)

fun user5KhsData(): List<KhsData> = buildStagedKhs(user5Students, user5GradesBySemester)

// User6: Hadi, real transcript (entry 2022). Staged snapshots Sem 1-9; transcript complete Sem 1-8.
// Code normalization vs catalog: MAT1101 transcript -> MTK1101; ILK1110 transcript name
// "Sistem Digital" -> catalog code ILK1110; ILK1107 taken in Sem 1 is skipped (course no
// longer exists in catalog, same treatment as other personas); USU110 -> USU1101;
// transcript MKWU taken in Sem 3 (2 courses) and Sem 4 (1) map to dummy MKWU31/32/41.
val user6Students = listOf(
    StagedStudent("221401041", "Hadi - Sem 1", 1),
    StagedStudent("221401042", "Hadi - Sem 2", 2),
    StagedStudent("221401043", "Hadi - Sem 3", 3),
    StagedStudent("221401044", "Hadi - Sem 4", 4),
    StagedStudent("221401045", "Hadi - Sem 5", 5),
    StagedStudent("221401046", "Hadi - Sem 6", 6),
    StagedStudent("221401047", "Hadi - Sem 7", 7),
    StagedStudent("221401048", "Hadi - Sem 8", 8),
    StagedStudent("221401049", "Hadi - Sem 9", 9),
)

private val user6GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2022, SemesterType.GANJIL) to listOf(
        GradeEntry("USU1106", "B", Grade.A),
        GradeEntry("ILK1109", "B", Grade.B),
        GradeEntry("USU1108", "B", Grade.A),
        GradeEntry("MTK1101", "B", Grade.A),
        GradeEntry("ILK1110", "B", Grade.B),
        GradeEntry("ILK1105", "B", Grade.C_PLUS),
        GradeEntry("ILK1106", "B", Grade.B),
        GradeEntry("ILK1108", "B", Grade.E),
    ),
    Pair(2022, SemesterType.GENAP) to listOf(
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1202", "B", Grade.B_PLUS),
        GradeEntry("ILK1201", "B", Grade.B),
        GradeEntry("ILK1205", "B", Grade.A),
        GradeEntry("ILK1207", "B", Grade.B_PLUS),
        GradeEntry("ILK1204", "B", Grade.C_PLUS),
        GradeEntry("ILK1206", "B", Grade.C),
        GradeEntry("USU1101", "A", Grade.A),
        GradeEntry("USU1109", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK1108", "A", Grade.E),
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2108", "B", Grade.A),
        GradeEntry("ILK2109", "B", Grade.B),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.E),
        GradeEntry("ILK2110", "B", Grade.C),
        GradeEntry("ILK2105", "B", Grade.C_PLUS),
        GradeEntry("ILK2107", "B", Grade.C),
        GradeEntry("MKWU31", "B", Grade.B_PLUS),
        GradeEntry("MKWU32", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("ILK2203", "B", Grade.B),
        GradeEntry("ILK2210", "B", Grade.A),
        GradeEntry("ILK2211", "B", Grade.E),
        GradeEntry("ILK2208", "B", Grade.E),
        GradeEntry("ILK2207", "B", Grade.B),
        GradeEntry("ILK2209", "B", Grade.E),
        GradeEntry("ILK2204", "B", Grade.E),
        GradeEntry("MKWU41", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK1108", "B", Grade.E),
        GradeEntry("ILK3107", "B", Grade.C_PLUS),
        GradeEntry("ILK3102", "B", Grade.D),
        GradeEntry("ILK3101", "B", Grade.B_PLUS),
        GradeEntry("ILK3105", "B", Grade.B_PLUS),
        GradeEntry("ILK3106", "B", Grade.C_PLUS),
        GradeEntry("ILK3103", "B", Grade.B_PLUS),
        GradeEntry("ILK3104", "B", Grade.B),
        GradeEntry("ILK3108", "A", Grade.B),
    ),
    Pair(2024, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
        GradeEntry("ILK3203", "B", Grade.B),
        GradeEntry("ILK3204", "B", Grade.C),
        GradeEntry("ILK3201", "B", Grade.B_PLUS),
        GradeEntry("ILK3202", "B", Grade.C),
        GradeEntry("ILK3205", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
        GradeEntry("ILK3210", "A", Grade.A),
    ),
    Pair(2025, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK1108", "B", Grade.B),
        GradeEntry("ILK4103", "B", Grade.B_PLUS),
        GradeEntry("ILK4107", "B", Grade.B_PLUS),
        GradeEntry("ILK4104", "B", Grade.C),
        GradeEntry("ILK4101", "B", Grade.B),
        GradeEntry("ILK4106", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.B),
    ),
    Pair(2025, SemesterType.GENAP) to listOf(
        GradeEntry("ILK4299", "A", Grade.T),
        GradeEntry("ILK2211", "B", Grade.B),
        GradeEntry("ILK2208", "B", Grade.A),
        GradeEntry("ILK1206", "B", Grade.E),
        GradeEntry("ILK2209", "B", Grade.A),
    ),
)

fun user6KhsData(): List<KhsData> = buildStagedKhs(user6Students, user6GradesBySemester)

// User7: Arin, real transcript (entry 2023). Staged snapshots Sem 1-7; transcript complete
// Sem 1-6, with Sem 6 fully Rekognisi (MBKM, no class in transcript -> class B in seed).
// Code normalization: Pancasila transcript USU1108 -> catalog USU1106; Bahasa Indonesia
// transcript USU1110 -> catalog USU1108; MKWU taken Sem 3 (2) and Sem 4 (1) and Sem 5 (1)
// map to dummy MKWU31/32/41/51 with transcript grades.
val user7Students = listOf(
    StagedStudent("231401001", "Arin - Sem 1", 1),
    StagedStudent("231401002", "Arin - Sem 2", 2),
    StagedStudent("231401003", "Arin - Sem 3", 3),
    StagedStudent("231401004", "Arin - Sem 4", 4),
    StagedStudent("231401005", "Arin - Sem 5", 5),
    StagedStudent("231401006", "Arin - Sem 6", 6),
    StagedStudent("231401007", "Arin - Sem 7", 7),
)

private val user7GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK1110", "B", Grade.B_PLUS),
        GradeEntry("ILK1105", "B", Grade.A),
        GradeEntry("ILK1108", "B", Grade.A),
        GradeEntry("USU1106", "B", Grade.A),
        GradeEntry("USU1108", "B", Grade.A),
        GradeEntry("ILK1106", "B", Grade.A),
        GradeEntry("ILK1109", "B", Grade.A),
        GradeEntry("MTK1101", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("USU1105", "A", Grade.A),
        GradeEntry("USU1109", "B", Grade.A),
        GradeEntry("ILK1201", "B", Grade.A),
        GradeEntry("ILK1205", "B", Grade.A),
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1202", "B", Grade.A),
        GradeEntry("ILK1207", "B", Grade.A),
        GradeEntry("ILK1204", "B", Grade.A),
        GradeEntry("ILK1206", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2107", "B", Grade.A),
        GradeEntry("ILK2109", "B", Grade.A),
        GradeEntry("ILK2110", "B", Grade.A),
        GradeEntry("ILK2105", "B", Grade.A),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK2108", "B", Grade.A),
        GradeEntry("ILK3107", "B", Grade.A),
        GradeEntry("ILK3102", "B", Grade.B),
        GradeEntry("MKWU31", "B", Grade.A),
        GradeEntry("MKWU32", "B", Grade.A),
    ),
    Pair(2024, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3201", "B", Grade.A),
        GradeEntry("ILK3202", "B", Grade.A),
        GradeEntry("ILK2203", "B", Grade.A),
        GradeEntry("ILK2210", "B", Grade.A),
        GradeEntry("ILK2211", "B", Grade.B_PLUS),
        GradeEntry("ILK2208", "B", Grade.A),
        GradeEntry("ILK2209", "B", Grade.A),
        GradeEntry("ILK2207", "B", Grade.A),
        GradeEntry("ILK2204", "B", Grade.A),
        GradeEntry("MKWU41", "B", Grade.A),
    ),
    Pair(2025, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK4103", "B", Grade.A),
        GradeEntry("ILK4104", "B", Grade.A),
        GradeEntry("ILK4101", "B", Grade.B_PLUS),
        GradeEntry("ILK3101", "B", Grade.B_PLUS),
        GradeEntry("ILK3105", "B", Grade.A),
        GradeEntry("ILK3106", "B", Grade.A),
        GradeEntry("ILK3103", "B", Grade.B),
        GradeEntry("ILK3104", "B", Grade.A),
        GradeEntry("ILK3108", "A", Grade.A),
        GradeEntry("MKWU51", "B", Grade.B_PLUS),
    ),
    Pair(2025, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3203", "B", Grade.A),
        GradeEntry("ILK3204", "B", Grade.A),
        GradeEntry("ILK3205", "B", Grade.A),
        GradeEntry("ILK3211", "A", Grade.A),
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
    ),
)

fun user7KhsData(): List<KhsData> = buildStagedKhs(user7Students, user7GradesBySemester)

// User8: Ira, real transcript (entry 2022). Staged snapshots Sem 1-7.
// Transcript Sem 1 screenshot only shows the graded rows (SATU duplicate-row bug), those
// 9 courses are the real Sem 1. She took leave for 2 calendar terms after Sem 5, so the
// grades map skips Genap 2024/2025 and Ganjil 2025/2026 entirely; her Genap 2025/2026
// term is her 6th study term. Code normalization same as User6 (MTK1101, ILK1110 name,
// ILK1107 skipped, USU110 -> USU1101); MKWU Sem 3 (2), Sem 4 (1), Sem 5 (1) -> dummy codes.
val user8Students = listOf(
    StagedStudent("221401051", "Ira - Sem 1", 1),
    StagedStudent("221401052", "Ira - Sem 2", 2),
    StagedStudent("221401053", "Ira - Sem 3", 3),
    StagedStudent("221401054", "Ira - Sem 4", 4),
    StagedStudent("221401055", "Ira - Sem 5", 5),
    StagedStudent("221401056", "Ira - Sem 6", 6),
    StagedStudent("221401057", "Ira - Sem 7", 7),
)

private val user8GradesBySemester: Map<Pair<Int, SemesterType>, List<GradeEntry>> = mapOf(
    Pair(2022, SemesterType.GANJIL) to listOf(
        GradeEntry("USU1106", "B", Grade.B_PLUS),
        GradeEntry("ILK1109", "B", Grade.B_PLUS),
        GradeEntry("USU1108", "B", Grade.B),
        GradeEntry("MTK1101", "B", Grade.A),
        GradeEntry("ILK1110", "B", Grade.B_PLUS),
        GradeEntry("ILK1105", "B", Grade.C_PLUS),
        GradeEntry("ILK1106", "B", Grade.A),
        GradeEntry("ILK1108", "B", Grade.C),
    ),
    Pair(2022, SemesterType.GENAP) to listOf(
        GradeEntry("ILK1203", "B", Grade.A),
        GradeEntry("ILK1202", "B", Grade.A),
        GradeEntry("ILK1201", "B", Grade.A),
        GradeEntry("ILK1205", "B", Grade.A),
        GradeEntry("ILK1207", "B", Grade.A),
        GradeEntry("ILK1204", "B", Grade.A),
        GradeEntry("ILK1206", "B", Grade.A),
        GradeEntry("USU1101", "A", Grade.A),
        GradeEntry("USU1109", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK2106", "B", Grade.A),
        GradeEntry("ILK2108", "B", Grade.C_PLUS),
        GradeEntry("ILK2109", "B", Grade.B_PLUS),
        GradeEntry("ILK2104", "B", Grade.A),
        GradeEntry("ILK3107", "A", Grade.B),
        GradeEntry("ILK2110", "B", Grade.A),
        GradeEntry("ILK2105", "B", Grade.B),
        GradeEntry("ILK2107", "B", Grade.A),
        GradeEntry("MKWU31", "B", Grade.A),
        GradeEntry("MKWU32", "B", Grade.A),
    ),
    Pair(2023, SemesterType.GENAP) to listOf(
        GradeEntry("ILK2203", "A", Grade.A),
        GradeEntry("ILK2210", "B", Grade.E),
        GradeEntry("ILK2211", "A", Grade.A),
        GradeEntry("ILK2208", "A", Grade.A),
        GradeEntry("ILK2207", "B", Grade.D),
        GradeEntry("ILK2209", "A", Grade.A),
        GradeEntry("MKWU41", "B", Grade.E),
    ),
    Pair(2024, SemesterType.GANJIL) to listOf(
        GradeEntry("ILK3102", "B", Grade.E),
        GradeEntry("ILK3101", "B", Grade.E),
        GradeEntry("ILK3105", "B", Grade.E),
        GradeEntry("ILK3106", "B", Grade.E),
        GradeEntry("ILK3103", "B", Grade.E),
        GradeEntry("ILK3104", "B", Grade.E),
        GradeEntry("ILK3108", "A", Grade.E),
        GradeEntry("MKWU51", "B", Grade.B_PLUS),
    ),
    Pair(2025, SemesterType.GENAP) to listOf(
        GradeEntry("ILK3207", "B", Grade.A),
        GradeEntry("ILK3203", "B", Grade.A),
        GradeEntry("ILK3201", "B", Grade.A),
        GradeEntry("ILK3206", "B", Grade.A),
        GradeEntry("ILK3202", "B", Grade.A),
        GradeEntry("ILK3204", "B", Grade.A),
        GradeEntry("ILK3208", "B", Grade.A),
    ),
)

fun user8KhsData(): List<KhsData> = buildStagedKhs(user8Students, user8GradesBySemester)
