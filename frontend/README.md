# PlayNow - Front-end (React)

```bash
npm install
npm run dev
```

## Estructura de `src/`

| Carpeta | Contenido |
|---|---|
| `componentes/` | Componentes reutilizables (TarjetaSubasta, Temporizador, FormularioPuja, RutaProtegida...) |
| `paginas/` | Una página por pantalla (Inicio, Login, Dashboard, PanelAdmin...) |
| `contexto/` | Contextos de datos, sesión (AuthProvider) y avisos |
| `hooks/` | Hook personalizado `useTemporizador` |
| `datos/` | Datos de demostración y almacenamiento local |
| `utilidades/` | Funciones de formato |
| `estilos/` | Hoja de estilos |

Mientras se conecta la API del back-end, los datos se guardan en el navegador (localStorage).
