package com.project.navigation

import android.net.Uri

const val PATIENT_ID_ARG = "patientId"
const val ECOMAPA_ID_ARG = "ecomapaId"
const val GENOGRAMA_ID_ARG = "genogramaId"
const val NETWORK_ID_ARG = "networkId"
const val MEMBER_ID_ARG = "memberId"

sealed class AppDestination(val route: String) {
    object Home : AppDestination("home")
    object AddPatient : AppDestination("add_patient")
    object Profile : AppDestination("profile")

    object PatientProfile : AppDestination("patient_profile/{$PATIENT_ID_ARG}") {
        fun createRoute(patientId: String): String = "patient_profile/${patientId.asRouteArg()}"
    }

    object EcomapaForm : AppDestination("ecomapa_form/{$PATIENT_ID_ARG}/{$ECOMAPA_ID_ARG}") {
        fun createRoute(patientId: String, ecomapaId: String): String =
            "ecomapa_form/${patientId.asRouteArg()}/${ecomapaId.asRouteArg()}"
    }

    object AddNetwork : AppDestination("add_network/{$PATIENT_ID_ARG}/{$ECOMAPA_ID_ARG}") {
        val routeWithOptionalNetworkId = "$route?$NETWORK_ID_ARG={$NETWORK_ID_ARG}"

        fun createRoute(patientId: String, ecomapaId: String, networkId: String? = null): String =
            "add_network/${patientId.asRouteArg()}/${ecomapaId.asRouteArg()}"
                .appendOptionalQuery(NETWORK_ID_ARG, networkId)
    }

    object EcomapaView : AppDestination("ecomapa_view/{$PATIENT_ID_ARG}/{$ECOMAPA_ID_ARG}") {
        fun createRoute(patientId: String, ecomapaId: String): String =
            "ecomapa_view/${patientId.asRouteArg()}/${ecomapaId.asRouteArg()}"
    }

    object GenogramaForm : AppDestination("genograma_form/{$PATIENT_ID_ARG}/{$GENOGRAMA_ID_ARG}") {
        fun createRoute(patientId: String, genogramaId: String): String =
            "genograma_form/${patientId.asRouteArg()}/${genogramaId.asRouteArg()}"
    }

    object AddFamilyMember : AppDestination("add_family_member/{$PATIENT_ID_ARG}/{$GENOGRAMA_ID_ARG}") {
        val routeWithOptionalMemberId = "$route?$MEMBER_ID_ARG={$MEMBER_ID_ARG}"

        fun createRoute(patientId: String, genogramaId: String, memberId: String? = null): String =
            "add_family_member/${patientId.asRouteArg()}/${genogramaId.asRouteArg()}"
                .appendOptionalQuery(MEMBER_ID_ARG, memberId)
    }

    object GenogramaView : AppDestination("genograma_view/{$PATIENT_ID_ARG}/{$GENOGRAMA_ID_ARG}") {
        fun createRoute(patientId: String, genogramaId: String): String =
            "genograma_view/${patientId.asRouteArg()}/${genogramaId.asRouteArg()}"
    }
}

private fun String.asRouteArg(): String = Uri.encode(this)

private fun String.appendOptionalQuery(name: String, value: String?): String {
    if (value.isNullOrBlank()) return this
    return "$this?$name=${value.asRouteArg()}"
}
