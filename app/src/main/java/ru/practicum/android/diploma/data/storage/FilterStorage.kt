package ru.practicum.android.diploma.data.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class FilterStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSalary(salary: Int?) {
        prefs.edit {
            if (salary == null) {
                remove(KEY_SALARY)
            } else {
                putInt(KEY_SALARY, salary)
            }
        }
    }

    fun saveOnlyWithSalary(onlyWithSalary: Boolean) {
        prefs.edit {
            putBoolean(KEY_ONLY_WITH_SALARY, onlyWithSalary)
        }
    }

    fun getSalary(): Int? {
        return if (prefs.contains(KEY_SALARY)) {
            prefs.getInt(KEY_SALARY, 0)
        } else {
            null
        }
    }

    fun getOnlyWithSalary(): Boolean {
        return prefs.getBoolean(KEY_ONLY_WITH_SALARY, DEFAULT_ONLY_WITH_SALARY)
    }

    fun clear() {
        prefs.edit { clear() }
    }
    private companion object {
        const val PREFS_NAME = "filter_prefs"
        const val KEY_SALARY = "salary"
        const val KEY_ONLY_WITH_SALARY = "only_with_salary"
        const val DEFAULT_ONLY_WITH_SALARY = false
    }
}
