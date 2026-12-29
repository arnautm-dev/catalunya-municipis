# Rodamón

**Rodamón** és una aplicació per a Android dissenyada per explorar Catalunya municipi a municipi, fer el seguiment de les teves visites, desbloquejar assoliments i descobrir el territori de manera interactiva.

---

## Característiques Principals

- **Mapa Interactiu de Catalunya**: Visualització completa de tots els 947 municipis catalans mitjançant gràfics vectorials (SVG) amb suport per a desplaçament, zoom i selecció tàctil.
- **Seguiment de Viatges**: Marca els municipis visitats, afegeix notes personals, puntuacions i desa els teus preferits.
- **Ruleta Viatgera**: Un sistema de destinació aleatòria amb animació de rotllana de noms que s'alenteix fins a triar el teu pròxim destínació d'aventura.
- **Sistema d'Assoliments**: Desbloqueja insígnies i fites a mesura que explores comarques i territoris.
- **Compartir Progrés**: Generació automàtica d'una imatge de resum amb les teues mètriques, títol d'explorador i mapa de visites per compartir amb amics.
- **Temes Visuals**: Suport complet per a mode clar, mode fosc i automàtic segons el sistema.
- **Gestió de Dades**: Exportació i importació local de dades en format JSON de manera segura.

---

## Arquitectura i Tecnologia

L'aplicació està desenvolupada seguint les directrius modernes d'Android:
- **UI**: Jetpack Compose i Material 3.
- **Estat**: Kotlin Coroutines i Flows reactius.
- **Emmagatzematge**: Base de dades local Room.
- **Gràfics**: Renderització vectorial per Canvas i SVG personalitzats.

---

## Estructura del Projecte

```
app/src/main/java/com/arnautmdev/rodamon/
├── data/
│   ├── catalog/      # Dades dels municipis de Catalunya
│   ├── db/           # Base de dades Room i DAOs
│   ├── model/        # Models de dades i estats
│   └── repository/   # Gestor de repositori i assoliments
└── ui/
    components/       # Mapa SVG, icones i components visuals
    screens/          # Pantalles d'Inici, Assoliments, Perfil i Detall
    theme/            # Colors, tipografia i temes de l'aplicació
```
