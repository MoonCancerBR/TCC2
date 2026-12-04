package com.project.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.data.model.EmotionalBond
import com.project.data.model.FamilyMember
import com.project.data.model.GenogramFiliation
import com.project.data.model.GenogramUnion
import com.project.data.model.Genograma
import com.project.data.model.Patient
import com.project.data.repository.GenogramaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class MemberFocusRequest(
    val genogramaId: String,
    val memberId: String,
    val requestId: Long
)

data class GenogramaState(
    val genogramas: List<Genograma> = emptyList(),
    val members: List<FamilyMember> = emptyList(),
    val offlineEgo: FamilyMember? = null, // EGO criado offline para exibição imediata
    val unions: List<GenogramUnion> = emptyList(),
    val filiations: List<GenogramFiliation> = emptyList(),
    val emotionalBonds: List<EmotionalBond> = emptyList(),
    val memberFocusRequest: MemberFocusRequest? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class GenogramaViewModel(private val repository: GenogramaRepository) : ViewModel() {

    private val _state = MutableStateFlow(GenogramaState())
    val state: StateFlow<GenogramaState> = _state
    private var nextMemberFocusRequestId = 0L

    // --- GENOGRAMAS BASICO ---

    fun loadGenogramas(patientId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.getGenogramas(patientId).collect { list ->
                _state.value = _state.value.copy(genogramas = list, isLoading = false)
            }
        }
    }

    fun createGenograma(patient: Patient, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            println("DEBUG: Iniciando criação de genograma para paciente: ${patient.name}")
            val idx = repository.createGenograma(patient.id, "Genograma Clínico")
            if (idx != null) {
                println("DEBUG: Genograma criado com ID: $idx")
                // Auto-povoar o Ego Offline First - garante criação local imediata
                val egoSexo = when(patient.gender.lowercase()) {
                    "masculino", "homem" -> "M"
                    "feminino", "mulher" -> "F"
                    else -> "Outro"
                }
                
                val egoMember = FamilyMember(
                    id = "",
                    genogramaId = idx,
                    patientId = patient.id,
                    nome = patient.name,
                    isEgo = true,
                    sexo = egoSexo,
                    geracao = 0,
                    vivo = true,
                    photoBase64 = patient.photoBase64
                )

                println("DEBUG: Tentando salvar EGO: ${egoMember.nome}")
                // Salvar EGO - funciona offline e online
                val egoId = repository.saveMember(patient.id, idx, egoMember)

                println("DEBUG: EGO salvo com ID: $egoId")
                // Se o EGO foi criado com sucesso (mesmo offline), carregar dados localmente
                if (egoId != null) {
                    // Adicionar EGO ao estado local para exibição imediata offline
                    val egoWithId = egoMember.copy(id = egoId)
                    _state.value = _state.value.copy(
                        members = listOf(egoWithId),
                        offlineEgo = egoWithId
                    )

                    // Tentar carregar do Firestore (pode não funcionar offline)
                    loadGenogramaNodesAndEdges(patient.id, idx)
                } else {
                    println("DEBUG: Falha ao criar EGO")
                }
                
                onCreated(idx)
            } else {
                println("DEBUG: Falha ao criar Genograma")
                _state.value = _state.value.copy(error = "Falha ao criar Genograma")
            }
        }
    }

    fun deleteGenograma(patientId: String, genogramaId: String) {
        viewModelScope.launch {
            repository.deleteGenograma(patientId, genogramaId)
        }
    }

    // --- CARREGAMENTO DE REDES DO GENOGRAMA ---

    fun loadGenogramaNodesAndEdges(patientId: String, genogramaId: String) {
        viewModelScope.launch {
            launch {
                repository.getMembers(patientId, genogramaId).collect { firestoreMembers ->
                    // Combinar membros do Firestore com EGO offline (se existir e não estiver na lista)
                    val offlineEgo = _state.value.offlineEgo
                    val allMembers = if (offlineEgo != null && offlineEgo.genogramaId == genogramaId) {
                        val egoExists = firestoreMembers.any { it.isEgo }
                        if (!egoExists) {
                            firestoreMembers + offlineEgo
                        } else {
                            // EGO já existe no Firestore, limpar estado offline
                            _state.value = _state.value.copy(offlineEgo = null)
                            firestoreMembers
                        }
                    } else {
                        firestoreMembers
                    }
                    _state.value = _state.value.copy(members = allMembers)
                }
            }
            launch {
                repository.getUnions(patientId, genogramaId).collect { lst ->
                    _state.value = _state.value.copy(unions = lst)
                }
            }
            launch {
                repository.getFiliations(patientId, genogramaId).collect { lst ->
                    _state.value = _state.value.copy(filiations = lst)
                }
            }
            launch {
                repository.getEmotionalBonds(patientId, genogramaId).collect { lst ->
                    _state.value = _state.value.copy(emotionalBonds = lst)
                }
            }
        }
    }

    // --- ADD / DELETE NODES & EDGES ---

    fun saveMember(
        patientId: String,
        genogramaId: String,
        member: FamilyMember,
        onSuccess: (String) -> Unit = {},
        focusAfterSave: Boolean = false
    ) {
        viewModelScope.launch {
            val id = repository.saveMember(patientId, genogramaId, member)
            if (id != null) {
                val savedMember = member.copy(id = id, genogramaId = genogramaId, patientId = patientId)
                val currentState = _state.value
                val updatedMembers = currentState.members
                    .filterNot { it.id == id }
                    .plus(savedMember)
                    .sortedBy { it.createdAt }
                val updatedOfflineEgo = currentState.offlineEgo?.let { offlineEgo ->
                    if (offlineEgo.id == id) savedMember else offlineEgo
                }

                _state.value = currentState.copy(
                    members = updatedMembers,
                    offlineEgo = updatedOfflineEgo
                )

                if (focusAfterSave) {
                    requestMemberFocus(genogramaId, id)
                }

                onSuccess(id)
            }
        }
    }

    fun syncEgoWithPatient(patient: Patient, genogramaId: String) {
        val ego = state.value.members.find { it.genogramaId == genogramaId && it.isEgo } ?: return
        val patientSexo = when (patient.gender.lowercase()) {
            "masculino", "homem" -> "M"
            "feminino", "mulher" -> "F"
            else -> "NB"
        }
        val syncedEgo = ego.copy(
            patientId = patient.id,
            genogramaId = genogramaId,
            nome = patient.name,
            nascimento = patient.birthDate,
            sexo = patientSexo,
            photoBase64 = patient.photoBase64
        )

        if (syncedEgo != ego) {
            saveMember(patient.id, genogramaId, syncedEgo)
        }
    }

    fun updateMemberPosition(patientId: String, genogramaId: String, memberId: String, offsetX: Float, offsetY: Float) {
        viewModelScope.launch {
            val member = state.value.members.find { it.id == memberId } ?: return@launch
            repository.saveMember(patientId, genogramaId, member.copy(offsetX = offsetX, offsetY = offsetY))
        }
    }
    fun deleteMember(patientId: String, genogramaId: String, memberId: String) {
        viewModelScope.launch {
            // Cascade delete: Remover uniões, filiações e laços emocionais atrelados
            state.value.unions.filter { it.membroA == memberId || it.membroB == memberId }.forEach {
                repository.deleteUnion(patientId, genogramaId, it.id)
            }
            state.value.filiations.filter { it.paiId == memberId || it.maeId == memberId || it.filhoId == memberId }.forEach {
                repository.deleteFiliation(patientId, genogramaId, it.id)
            }
            state.value.emotionalBonds.filter { it.membroAId == memberId || it.membroBId == memberId }.forEach {
                repository.deleteEmotionalBond(patientId, genogramaId, it.id)
            }
            // Deletar o membro em si
            repository.deleteMember(patientId, genogramaId, memberId) 
        }
    }

    fun saveUnion(patientId: String, genogramaId: String, union: GenogramUnion, focusMemberId: String? = null) {
        viewModelScope.launch {
            val saved = repository.saveUnion(patientId, genogramaId, union)
            if (!saved) return@launch
            val savedUnion = union.copy(genogramaId = genogramaId, patientId = patientId)
            val currentState = _state.value
            _state.value = currentState.copy(
                unions = currentState.unions.filterNot { it.id == savedUnion.id }.plus(savedUnion)
            )
            focusMemberId?.let { requestMemberFocus(genogramaId, it) }
        }
    }
    fun deleteUnion(patientId: String, genogramaId: String, unionId: String) {
        viewModelScope.launch { repository.deleteUnion(patientId, genogramaId, unionId) }
    }

    fun saveFiliation(patientId: String, genogramaId: String, filiation: GenogramFiliation, focusMemberId: String? = null) {
        viewModelScope.launch {
            val saved = repository.saveFiliation(patientId, genogramaId, filiation)
            if (!saved) return@launch
            val savedFiliation = filiation.copy(genogramaId = genogramaId, patientId = patientId)
            val currentState = _state.value
            _state.value = currentState.copy(
                filiations = currentState.filiations.filterNot { it.id == savedFiliation.id }.plus(savedFiliation)
            )
            focusMemberId?.let { requestMemberFocus(genogramaId, it) }
        }
    }
    fun deleteFiliation(patientId: String, genogramaId: String, filiationId: String) {
        viewModelScope.launch { repository.deleteFiliation(patientId, genogramaId, filiationId) }
    }

    fun saveEmotionalBond(patientId: String, genogramaId: String, bond: EmotionalBond, focusMemberId: String? = null) {
        viewModelScope.launch {
            val saved = repository.saveEmotionalBond(patientId, genogramaId, bond)
            if (!saved) return@launch
            val savedBond = bond.copy(genogramaId = genogramaId, patientId = patientId)
            val currentState = _state.value
            _state.value = currentState.copy(
                emotionalBonds = currentState.emotionalBonds.filterNot { it.id == savedBond.id }.plus(savedBond)
            )
            focusMemberId?.let { requestMemberFocus(genogramaId, it) }
        }
    }
    fun deleteEmotionalBond(patientId: String, genogramaId: String, bondId: String) {
        viewModelScope.launch { repository.deleteEmotionalBond(patientId, genogramaId, bondId) }
    }

    fun duplicateGenograma(patientId: String, originalGenogramaId: String, currentTitle: String) {
        viewModelScope.launch {
            val title = if (currentTitle.isBlank()) "Genograma Clínico" else currentTitle
            repository.duplicateGenograma(patientId, originalGenogramaId, "$title Cópia")
        }
    }

    fun renameGenograma(patientId: String, genogramaId: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameGenograma(patientId, genogramaId, newTitle)
        }
    }

    fun consumeMemberFocusRequest(requestId: Long) {
        val currentRequest = _state.value.memberFocusRequest
        if (currentRequest?.requestId == requestId) {
            _state.value = _state.value.copy(memberFocusRequest = null)
        }
    }

    private fun requestMemberFocus(genogramaId: String, memberId: String) {
        nextMemberFocusRequestId += 1
        _state.value = _state.value.copy(
            memberFocusRequest = MemberFocusRequest(
                genogramaId = genogramaId,
                memberId = memberId,
                requestId = nextMemberFocusRequestId
            )
        )
    }

    suspend fun exportGenogramasData(patientId: String): GenogramaRepository.GenogramaExportData {
        return repository.exportGenogramasData(patientId)
    }
}
