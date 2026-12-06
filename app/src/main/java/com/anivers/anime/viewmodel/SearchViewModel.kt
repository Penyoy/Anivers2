package com.anivers.anime.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anivers.anime.data.model.Anime
import com.anivers.anime.data.repository.AnimeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel(private val repo: AnimeRepository = AnimeRepository()) : ViewModel() {
    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query
    private val _results = MutableStateFlow<List<Anime>>(emptyList())
    val results: StateFlow<List<Anime>> = _results
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    private val _preview = MutableStateFlow<List<Anime>>(emptyList())
    val preview: StateFlow<List<Anime>> = _preview
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    private val _hasSearched = MutableStateFlow(false)
    val hasSearched: StateFlow<Boolean> = _hasSearched
    private val _sort = MutableStateFlow("Terbaru")
    val sort: StateFlow<String> = _sort
    private val _statusFilter = MutableStateFlow("Semua")
    val statusFilter: StateFlow<String> = _statusFilter

    private var debounce: Job? = null
    private var lastPreview: String = ""

    // Client validation is UX only - the proxy repeats these limits server-side.
    private fun normalize(input: String): String =
        input.trim().replace(Regex("[\\u0000-\\u001F<>]"), "").take(80)

    fun updateInput(value: String) { _input.value = normalize(value) }
    fun setHasSearched(value: Boolean) { _hasSearched.value = value }
    fun setSort(value: String) { _sort.value = value }
    fun setStatusFilter(value: String) { _statusFilter.value = value }

    /** Restore state when returning from a detail screen. Never overwrite a typed query. */
    fun restore(initialQuery: String) {
        if (initialQuery.isBlank() || _input.value.isNotBlank()) return
        _input.value = normalize(initialQuery)
        search(initialQuery)
    }

    fun search(raw: String) {
        val q = normalize(raw)
        if (q.length < 2) return
        _input.value = q
        _query.value = q
        _hasSearched.value = true
        debounce?.cancel()
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val list = repo.search(q)
                _results.value = list.filter { it.url.isNotEmpty() && it.url != "undefined" }
            } catch (e: Exception) {
                _results.value = emptyList()
                _error.value = e.message?.take(120) ?: "Gagal mencari anime"
            } finally {
                _loading.value = false
            }
        }
    }

    fun preview(raw: String) {
        debounce?.cancel()
        val q = normalize(raw)
        if (q.length < 2) { _preview.value = emptyList(); return }
        if (q == lastPreview && _preview.value.isNotEmpty()) return
        debounce = viewModelScope.launch {
            delay(320)
            try {
                val list = repo.search(q)
                lastPreview = q
                _preview.value = list.take(6)
            } catch (_: Exception) {
                _preview.value = emptyList()
            }
        }
    }

    fun clear() {
        debounce?.cancel()
        _input.value = ""
        _query.value = ""
        _results.value = emptyList()
        _preview.value = emptyList()
        _error.value = null
        _hasSearched.value = false
        _sort.value = "Terbaru"
        _statusFilter.value = "Semua"
        lastPreview = ""
    }
}
