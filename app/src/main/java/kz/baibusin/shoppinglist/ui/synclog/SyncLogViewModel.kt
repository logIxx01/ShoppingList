package kz.baibusin.shoppinglist.ui.synclog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kz.baibusin.shoppinglist.data.local.SyncLogEntity
import kz.baibusin.shoppinglist.data.repository.SyncRepository

class SyncLogViewModel(private val syncRepository: SyncRepository) : ViewModel() {

    /** null — журнал ещё читается из базы. */
    val entries: StateFlow<List<SyncLogEntity>?> = syncRepository.observeLog()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun syncNow() {
        viewModelScope.launch { syncRepository.syncNow() }
    }

    fun clear() {
        viewModelScope.launch { syncRepository.clearFinished() }
    }
}
