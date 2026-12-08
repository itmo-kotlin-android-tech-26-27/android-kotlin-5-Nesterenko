package ru.performanceugc.lr3.ui.entry

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import ru.performanceugc.lr3.data.BriefRepository

@HiltViewModel
class EntryViewModel @Inject constructor(repository: BriefRepository) : ViewModel() {
    val creators = repository.creators
}
