# Aturan R8 tambahan.

# M5: sherpa-onnx memanggil kelas Kotlin-nya lewat nama dari kode native (JNI). Jangan diganti nama atau dibuang.
-keep class com.k2fsa.sherpa.onnx.** { *; }
