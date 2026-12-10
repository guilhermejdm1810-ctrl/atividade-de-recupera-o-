// package com.seuprojeto.nome  (use o package do seu projeto)

import android.Manifest
import android.content.ContentResolver
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Desafio 2 - Consulta Otimizada ao MediaStore (Módulo 3)
 * Lista no Logcat o nome e o tamanho (KB) das imagens da galeria,
 * usando Content Provider nativo + Coroutine (Dispatchers.IO) e limite de 10 resultados.
 */
class MainActivity : AppCompatActivity() {

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
            if (concedida) {
                lifecycleScope.launch { listarImagens(contentResolver, limite = 10, offset = 0) }
            } else {
                Log.w(TAG, "Permissão negada: não é possível ler as imagens.")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val permissao = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

        permissionLauncher.launch(permissao)
    }

    private suspend fun listarImagens(
        resolver: ContentResolver,
        limite: Int = 10,
        offset: Int = 0
    ) = withContext(Dispatchers.IO) {
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.SIZE
        )

        // Paginação via Bundle (LIMIT/OFFSET), forma correta no Android 8+
        val args = Bundle().apply {
            putInt(ContentResolver.QUERY_ARG_LIMIT, limite)
            putInt(ContentResolver.QUERY_ARG_OFFSET, offset)
            putStringArray(
                ContentResolver.QUERY_ARG_SORT_COLUMNS,
                arrayOf(MediaStore.Images.Media.DATE_ADDED)
            )
            putInt(
                ContentResolver.QUERY_ARG_SORT_DIRECTION,
                ContentResolver.QUERY_SORT_DIRECTION_DESCENDING
            )
        }

        resolver.query(uri, projection, args, null)?.use { cursor ->
            val colNome = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val colTam = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

            while (cursor.moveToNext()) {
                val nome = cursor.getString(colNome)
                val tamanhoKb = cursor.getLong(colTam) / 1024
                Log.d(TAG, "Imagem: $nome | Tamanho: $tamanhoKb KB")
            }
        }
    }

    companion object {
        private const val TAG = "MediaStoreQuery"
    }
}
