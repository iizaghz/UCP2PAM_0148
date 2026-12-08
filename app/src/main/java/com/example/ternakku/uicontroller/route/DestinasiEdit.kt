package com.example.ternakku.uicontroller.route

object DestinasiEdit : DestinasiNavigasi {
    override val route = "edit"
    override val titleRes = "Edit Hewan"

    const val itemIdArg = "idHewan"

    val routeWithArgs =
        "$route/{$itemIdArg}"
}