package id.andreasmlbngaol.kra.academic.domain.repository

import id.andreasmlbngaol.kra.academic.domain.model.Student

/** Access to student records. */
interface StudentRepository {
    /** Returns the student with [nim], or `null` if not found. */
    fun getStudentByNim(nim: String): Student?

    /** Stores [hash] as the password hash of [nim]; true when the student exists. */
    fun updatePasswordHash(nim: String, hash: String): Boolean
}
