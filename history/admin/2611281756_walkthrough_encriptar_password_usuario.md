---
module: admin
type: walkthrough
status: done
related_task: 2611281756
created: 2611281756
---

# Walkthrough: Encriptación de Contraseñas al Registrar Usuario

## 1. Cambio Realizado
- En [UsuarioService.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/main/java/com/construplan/admin/service/UsuarioService.java#L59-L62), dentro de `registrarUsuario(Usuario usuario)`:
  - Se habilitó `usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));` usando el bean `BCryptPasswordEncoder` definido en `SecurityConfig`.
  - Se eliminaron las trazas `System.out.print` / `System.out.println` que imprimían la entidad `Usuario` (con la clave sin encriptar) en consola.

## 2. Verificación
- Prueba unitaria agregada en [UsuarioServiceTest.java](file:///c:/Users/eduar/Desktop/CIBERTEC/VI%20CICLO/PROYECTO%20INTEGRADOR/ConstruPlan2/src/test/java/com/construplan/admin/service/UsuarioServiceTest.java):
  - `encodesPasswordBeforeSavingNewUser`: comprueba que `save(...)` recibe el hash de `PasswordEncoder.encode(...)` y nunca el texto plano.
  - `rejectsShortPasswordBeforeEncoding`: comprueba que una contraseña menor a 6 caracteres falla antes de invocar al encoder.
- Ejecución con Maven offline (`-o`): **2 pruebas ejecutadas, 0 fallos (`BUILD SUCCESS`)**.
- Para probar manualmente: ingresar como `ADMIN` → **Usuarios → Nuevo Usuario**, crear un usuario y verificar en MySQL (`SELECT username, password FROM usuario;`) que el valor inicia con `$2a$`.
