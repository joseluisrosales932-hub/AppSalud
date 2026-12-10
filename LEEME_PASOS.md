# App Salud – proyecto listo para abrir

1. Descomprime el zip.
2. Pon `google-services.json` (el que descargaste de Firebase) dentro de la carpeta `app/`
   (junto a `app/build.gradle.kts`).
3. Android Studio > File > Open > selecciona la carpeta AppSalud > espera el Sync.
4. En Firebase: Firestore Database > crear base de datos > pestaña Reglas:

   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /records/{id} {
         allow read, write: if true;
       }
     }
   }

5. Run (triángulo verde). Primera vez: onboarding. Después: splash > Home.
   Para ver otra vez el onboarding: Ajustes > Apps > App Salud > Borrar datos.
