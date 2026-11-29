---
module: admin
type: implementation_plan
status: done
related_task: 2611281756
created: 2611281756
---

# Plan: Encriptar contraseña con BCrypt al registrar usuarios desde Admin

1. Habilitar `passwordEncoder.encode(usuario.getPassword())` en `UsuarioService.registrarUsuario` después de validar los campos y antes de persistir.
2. Eliminar las impresiones de consola que exponían la entidad `Usuario` con contraseña en texto plano.
3. Validar el comportamiento con prueba unitaria en `UsuarioServiceTest`.
