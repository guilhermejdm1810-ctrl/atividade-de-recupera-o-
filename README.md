# Desafio 2 - Consulta Otimizada ao MediaStore (Módulo 3)

Aplicativo Android (Kotlin) que usa o Content Provider nativo
`MediaStore.Images.Media.EXTERNAL_CONTENT_URI` e uma Corrotina com `Dispatchers.IO`
para listar no Logcat o nome e o tamanho (em KB) das imagens da galeria do emulador,
com limite de 10 resultados (paginação) para economizar memória.

## Como executar
1. Abra o projeto no Android Studio.
2. Rode no emulador (precisa ter imagens na galeria).
3. Aceite a permissão de acesso às imagens.
4. Abra o Logcat e filtre pela tag `MediaStoreQuery`.

## Permissões (AndroidManifest.xml)
```xml
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
```

## Autor
Nome do aluno: Guilherme Saymon Mendonça Silva 
