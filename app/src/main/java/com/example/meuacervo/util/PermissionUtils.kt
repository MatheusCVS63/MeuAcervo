package com.example.meuacervo.util

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/*
MEUACERVO - Verificação de permissões

Mesma ideia da classe PermissionUtils da aula 5.

O pedido da permissão é feito na tela de cadastro. No Compose,
em vez de ActivityCompat.requestPermissions e
onRequestPermissionsResult, usamos um "lançador"
(rememberLauncherForActivityResult) que recebe a resposta.
 */

object PermissionUtils {

    // Valida se as permissões foram concedidas
    fun validate(context: Context, permissions: Array<String>): Boolean {

        for (permission in permissions) {

            val result = ContextCompat.checkSelfPermission(context, permission)

            if (result != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }

        return true
    }
}
