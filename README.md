# Lab 22 — JNI Demo (Android NDK + CMake)

## Présentation

Ce laboratoire construit une application Android **JNIDemo** capable de communiquer avec du code natif C++ via **JNI (Java Native Interface)**. L'application appelle plusieurs fonctions natives, envoie des paramètres Java vers C++, récupère des résultats calculés côté natif, et illustre le chargement correct de la bibliothèque partagée `.so`.

---

## Objectifs pédagogiques

- Créer un projet Android avec support C++ (NDK + CMake)
- Comprendre le rôle de JNI, NDK, CMake et la bibliothèque `.so`
- Déclarer et appeler des méthodes natives depuis Java
- Manipuler des types simples et complexes entre Java et C++ (`jstring`, `jint`, `jintArray`)
- Gérer les erreurs fréquentes (`UnsatisfiedLinkError`, overflow, null)
- Lire les logs natifs dans Logcat
- Appliquer les bonnes pratiques JNI (libération mémoire, réduction des allers-retours)
---
## Demonstration

https://youtube.com/shorts/9DgtcoGz1x8?feature=share

---
## Architecture

```
Java / MainActivity
  → appelle une méthode native déclarée avec le mot-clé native
  → Android charge libnative-lib.so via System.loadLibrary("native-lib")
  → JNI transmet l'appel au code C++ (native-lib.cpp)
  → C++ exécute le traitement et renvoie le résultat
  → Java affiche le résultat dans l'interface
```

---

## Structure du projet

```
app/
├── src/main/
│   ├── cpp/
│   │   ├── CMakeLists.txt        ← script de build natif
│   │   └── native-lib.cpp        ← implémentation C++ des fonctions JNI
│   ├── java/com/example/lab_122_sas_houda/
│   │   └── MainActivity.java     ← interface Java + déclaration native
│   └── res/
│       ├── layout/activity_main.xml
│       ├── drawable/card_bg.xml
│       └── values/
│           ├── strings.xml
│           └── themes.xml
└── build.gradle.kts              ← lien Gradle → CMake
```

---

## Composants clés

| Composant | Rôle |
|---|---|
| **JNI** | Interface Java ↔ C++ |
| **NDK** | Outils de compilation native pour Android |
| **CMake** | Script de build de la bibliothèque `.so` |
| **`libnative-lib.so`** | Bibliothèque partagée chargée à l'exécution |
| **Logcat (tag `JNI_DEMO`)** | Diagnostic des appels natifs |

---

## Fonctions natives implémentées

### 1. `helloFromJNI()` → `String`
Retourne un message depuis le code C++.
```java
public native String helloFromJNI();
```
```cpp
JNIEXPORT jstring JNICALL
Java_com_example_lab_1122_1sas_1houda_MainActivity_helloFromJNI(JNIEnv* env, jobject) {
    LOGI("Appel de helloFromJNI depuis le natif");
    return env->NewStringUTF("Hello from C++ via JNI !");
}
```

---

### 2. `factorial(int n)` → `int`
Calcule la factorielle avec contrôle d'erreur.

| Entrée | Résultat | Code retour |
|---|---|---|
| `n = 10` | `3628800` | positif ✅ |
| `n = -5` | erreur n négatif | `-1` ❌ |
| `n = 20` | overflow `int` détecté | `-2` ⚠️ |

```java
public native int factorial(int n);
```
```cpp
JNIEXPORT jint JNICALL
Java_com_example_lab_1122_1sas_1houda_MainActivity_factorial(JNIEnv* env, jobject, jint n) {
    if (n < 0) { LOGE("Erreur : n negatif"); return -1; }
    long long fact = 1;
    for (int i = 1; i <= n; i++) {
        fact *= i;
        if (fact > INT_MAX) { LOGE("Overflow detecte pour n=%d", n); return -2; }
    }
    LOGI("Factoriel de %d = %lld", n, fact);
    return static_cast<jint>(fact);
}
```

---

### 3. `reverseString(String s)` → `String`
Inverse une chaîne Java côté C++ avec `std::reverse`.

| Entrée | Résultat |
|---|---|
| `"JNI is powerful!"` | `"!lufrewop si INJ"` |
| `""` | `""` (chaîne vide) |

```java
public native String reverseString(String s);
```
```cpp
JNIEXPORT jstring JNICALL
Java_com_example_lab_1122_1sas_1houda_MainActivity_reverseString(JNIEnv* env, jobject, jstring javaString) {
    const char* chars = env->GetStringUTFChars(javaString, nullptr);
    std::string s(chars);
    env->ReleaseStringUTFChars(javaString, chars);  // libération obligatoire
    std::reverse(s.begin(), s.end());
    return env->NewStringUTF(s.c_str());
}
```

---

### 4. `sumArray(int[] values)` → `int`
Calcule la somme d'un tableau Java côté natif.

| Entrée | Résultat |
|---|---|
| `{10, 20, 30, 40, 50}` | `150` |
| `{}` (vide) | `0` |

```java
public native int sumArray(int[] values);
```
```cpp
JNIEXPORT jint JNICALL
Java_com_example_lab_1122_1sas_1houda_MainActivity_sumArray(JNIEnv* env, jobject, jintArray array) {
    jsize len = env->GetArrayLength(array);
    jint* elements = env->GetIntArrayElements(array, nullptr);
    long long sum = 0;
    for (jsize i = 0; i < len; i++) sum += elements[i];
    env->ReleaseIntArrayElements(array, elements, 0);  // libération obligatoire
    return static_cast<jint>(sum);
}
```

---

## CMakeLists.txt

```cmake
cmake_minimum_required(VERSION 3.22.1)
project("jnidemo")

add_library(native-lib SHARED native-lib.cpp)

find_library(log-lib log)

target_link_libraries(native-lib ${log-lib})
```

> Le nom `native-lib` doit correspondre exactement à `System.loadLibrary("native-lib")`.  
> Android ajoute automatiquement le préfixe `lib` et l'extension `.so`.

---

## build.gradle.kts (extrait)

```kotlin
externalNativeBuild {
    cmake {
        path = file("src/main/cpp/CMakeLists.txt")
    }
}
```

---

## Chargement de la bibliothèque

```java
static {
    System.loadLibrary("native-lib");
}
```

> Sans ce bloc `static`, Android ne trouvera pas l'implémentation native → `UnsatisfiedLinkError`.

---

## Point critique : JNI Name Mangling

Le package `com.example.lab_122_sas_houda` contient des underscores et des chiffres.  
En JNI, le caractère `_` devient `_1` dans le nom de la fonction C++.

```
com.example.lab_122_sas_houda.MainActivity.helloFromJNI
→ Java_com_example_lab_1122_1sas_1houda_MainActivity_helloFromJNI
```

| Caractère Java | Encodage JNI |
|---|---|
| `.` (séparateur de package) | `_` |
| `_` dans un identifiant | `_1` |
| Chiffres | inchangés |

---

## Logs Logcat natifs

Filtrer avec le tag **`JNI_DEMO`** dans Android Studio → Logcat :

```
I/JNI_DEMO: Appel de helloFromJNI depuis le natif
I/JNI_DEMO: Factoriel de 10 calcule en natif = 3628800
E/JNI_DEMO: Erreur : n negatif
E/JNI_DEMO: Overflow detecte pour n=20
I/JNI_DEMO: String inversee = !lufrewop si INJ
I/JNI_DEMO: Somme du tableau = 150
```

---

## Tests guidés (étape 10)

| Test | Appel | Résultat attendu |
|---|---|---|
| Valeur normale | `factorial(10)` | `3628800` |
| Valeur négative | `factorial(-5)` | `-1` (code erreur) |
| Dépassement int | `factorial(20)` | `-2` (overflow) |
| Chaîne normale | `reverseString("JNI is powerful!")` | `"!lufrewop si INJ"` |
| Chaîne vide | `reverseString("")` | `""` |
| Tableau normal | `sumArray({10,20,30,40,50})` | `150` |
| Tableau vide | `sumArray({})` | `0` |

---

## Erreurs fréquentes

### `UnsatisfiedLinkError`
- Nom de bibliothèque incorrect dans `loadLibrary`
- Signature JNI incorrecte (package ou nom de classe modifié)
- `.so` non générée (vérifier CMake + NDK installés)

### Compilation C++ échoue
- Oubli de `#include <algorithm>` pour `std::reverse`
- Oubli de `#include <climits>` pour `INT_MAX`

### Crash sur String
- Oubli de `ReleaseStringUTFChars` après `GetStringUTFChars`
- Oubli de `ReleaseIntArrayElements` après `GetIntArrayElements`

---

## Bonnes pratiques JNI

1. **Réduire les allers-retours** Java ↔ natif (chaque transition a un coût)
2. **Toujours libérer** les ressources JNI (`Release...` après chaque `Get...`)
3. **Utiliser Logcat** (`__android_log_print`) pour le diagnostic natif
4. **`extern "C"`** indispensable pour éviter le name mangling C++
5. **Vérifier les pointeurs nuls** avant d'utiliser `jstring`, `jintArray`, etc.

---

## Résumé des résultats attendus

```
helloFromJNI()            → Hello from C++ via JNI !
factorial(10)             → 3628800
reverseString("JNI is powerful!") → !lufrewop si INJ
sumArray({10,20,30,40,50})        → 150
```

---

## Conclusion

JNI est une passerelle puissante entre Java et C++, utile pour :
- **Calcul intensif** (image, chiffrement, moteur de jeu)
- **Réutilisation** de bibliothèques C/C++ existantes (OpenCV, etc.)
- **Protection partielle** de logique sensible
- **Interaction bas niveau** avec les API Android natives

Ce laboratoire constitue un point de départ solide vers des projets plus avancés : chiffrement natif, traitement d'image, IA embarquée, sécurité applicative Android.
