===============================================
IMPORTANT: Image-Based Lighting (IBL) pentru Filament
===============================================

Aplicația folosește un fișier KTX pentru iluminare realistă (IBL - Image-Based Lighting).

OPȚIUNI:

1. SOLUȚIE SIMPLĂ (Fără IBL):
   - Aplicația va funcționa fără fișier IBL
   - Modelele vor fi iluminate cu directional light simplu
   - Codul are fallback automat (vezi ModelLoader.kt linia 163)
   - Nu e nevoie de niciun fișier suplimentar

2. SOLUȚIE AVANSATĂ (Cu IBL pentru iluminare realistă):
   - Download un fișier IBL pregătit de la:
     https://github.com/google/filament/tree/main/third_party/environments

   - Sau generează propriul tău IBL cu cmgen (tool Filament):
     https://github.com/google/filament/releases

   - Plasează fișierul default_ibl.ktx în acest folder (app/src/main/assets/)

RECOMANDARE:
- Pentru demo/testare: Nu e necesar fișier IBL
- Pentru producție: Adaugă un fișier IBL pentru iluminare mai realistă

===============================================
