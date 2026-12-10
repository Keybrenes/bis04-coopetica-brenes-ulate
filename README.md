# Sistema de gestión de CoopeTica R.L.

**BIS04 – Programación II** · Universidad Latina de Costa Rica · Cuatrimestre C3-2026
Prof. Bryan Alejandro Vega Rondón

## Integrantes

| Nombre | Carné |
|---|---|
| Keilly Valeria Brenes Sáenz | 20230114493 |
| Eduard Ulate Cerdas | 20170110268 |

## Descripción

Aplicación de escritorio en Java (Swing) para la gestión de CoopeTica R.L., una cooperativa de ahorro y crédito. Permite administrar:

- **Sucursales** y **asociados**
- **Aportes** (depósitos y retiros)
- **Cuentas** de ahorro y corrientes
- **Préstamos** con sus **cuotas** mensuales
- **Reportes** de asociados por sucursal y de préstamos activos

Los datos se guardan en archivos de texto en la carpeta `datos/` al cerrar el programa y se cargan automáticamente al abrirlo.

## Requisitos

- JDK 25 o superior
- Apache NetBeans
- JUnit 4 (incluido en NetBeans) para las pruebas
- Git y GitHub

## Ejecución

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Keybrenes/bis04-coopetica-brenes-ulate.git
   ```
2. En NetBeans: **File > Open Project** y elegir la carpeta clonada.
3. **Clean and Build** (Shift+F11) y **Run Project** (F6).
   La clase principal es `cr.ac.ulatina.coopetica.vista.VentanaPrincipal`.
4. Para cerrar y guardar los datos, cerrar la ventana principal con la X y responder **Sí**.

Para correr las pruebas: **Test Project** (Alt+F6). Son 90 pruebas JUnit.

## Estructura del repositorio

| Carpeta | Contenido |
|---|---|
| `src/` | Código fuente (paquete `cr.ac.ulatina.coopetica`: modelo, estrategia, servicio, persistencia, reportes, vista) |
| `test/` | Pruebas unitarias JUnit 4 |
| `datos/` | Archivos de datos del sistema |
| `docs/` | Diagrama UML y manuales |
| `capturas/` | Capturas de pantalla de todas las ventanas |

## Documentación

- [Manual de usuario](docs/Manual_de_usuario.pdf)
- [Manual técnico](docs/Manual_tecnico.pdf)
- [Diagrama de clases (imagen)](docs/modelo.png) · [fuente PlantUML](docs/modelo.puml)

## Estado del proyecto

Versión final entregada (etiqueta `v1.0-entrega`).
