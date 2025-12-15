# App Señaleros – Plataforma de Simulación y Capacitación Ferroviaria

## 📌 Descripción del Proyecto
Este proyecto consiste en el desarrollo de una aplicación interactiva orientada a la **capacitación del personal señalero ferroviario**.  
La plataforma combina un **simulador de escenarios operativos** con **herramientas educativas complementarias**, permitiendo entrenar la toma de decisiones en situaciones normales y atípicas dentro de un entorno controlado.

El objetivo principal es **reducir errores humanos**, fortalecer el criterio operativo y acompañar el proceso formativo tanto de aspirantes como de personal en actividad.

---

## 🎯 Objetivo
Desarrollar una solución formativa que permita:
- Simular escenarios reales del ámbito ferroviario.
- Evaluar el desempeño del usuario ante distintas situaciones operativas.
- Reforzar conocimientos teóricos mediante recursos educativos integrados.
- Mejorar la preparación del personal señalero previo a su desempeño en campo.

---

## 🔍 Alcance del Proyecto
El proyecto abarca:
- Simulación de escenarios operativos ferroviarios.
- Gestión de usuarios con autenticación y roles.
- Evaluación básica del desempeño del usuario.
- Persistencia de datos y control de acceso seguro.

Quedan fuera del alcance:
- Integración con sistemas ferroviarios reales.
- Despliegue en entornos productivos institucionales.
- Validaciones operativas oficiales.

---

## ⚙️ Tecnologías Utilizadas

### Backend
- **Java 17**
- **Spring Boot**
- **Spring Security**
- **JWT (JSON Web Token)**
- **Maven**
- **JUnit** (pruebas unitarias)

### Base de Datos
- **MySQL**
- **H2** (entorno de pruebas)

### Frontend
- **Angular**

---

## 🧱 Arquitectura General
La aplicación sigue una arquitectura en capas:
- **Capa de presentación** (Frontend Angular)
- **Capa de lógica de negocio** (Spring Boot)
- **Capa de persistencia** (JPA / Base de datos)

Se prioriza la separación de responsabilidades, escalabilidad y mantenibilidad del sistema.

---

## 🔐 Seguridad
- Autenticación basada en **JWT**.
- Control de acceso según rol de usuario.
- Protección de endpoints mediante Spring Security.

---

## 🚧 Estado del Proyecto
El proyecto se encuentra en **fase de desarrollo académico**, con funcionalidades base implementadas y preparado para futuras extensiones, como:
- Nuevos escenarios simulados.
- Métricas de desempeño más avanzadas.
- Mayor interacción en el módulo de formación.

---

## 👤 Autora
**Agustina Iñiguez**  
Proyecto académico – Carrera de Sistemas  
Repositorio:  
👉 https://github.com/AgustinaIniguez/appsenaleros.git
