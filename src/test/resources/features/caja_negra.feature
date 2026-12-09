# language: es
@cajanegra
Característica: Pruebas de caja negra de SI-GESTA
  Como responsable de calidad de SI-GESTA
  Quiero diseñar los casos con técnicas de caja negra (partición de equivalencia,
  adivinanza de errores, valores límite y tabla de decisión)
  Para comprobar el comportamiento del sistema solo a partir de sus entradas y salidas

  # Ningún escenario crea, modifica ni borra datos: solo inicia sesión y consulta.

  Antecedentes:
    Dado que el usuario abre la página de inicio de sesión de SI-GESTA

  # ------------------------------------------------------------------
  # Partición de equivalencia: credenciales de inicio de sesión
  #   Clase válida:   correo registrado + contraseña correcta
  #   Clases inválidas: contraseña incorrecta | correo no registrado | campos vacíos
  # ------------------------------------------------------------------

  @particion @CN01
  Escenario: CN01 Partición válida - correo registrado y contraseña correcta
    Cuando ingresa el correo "admin@sigesta.com" y la contraseña "password"
    Y envía el formulario de inicio de sesión
    Entonces ingresa al módulo "Panel de control"

  @particion
  Esquema del escenario: <id> Partición inválida - <clase>
    Cuando ingresa el correo "<correo>" y la contraseña "<contrasena>"
    Y envía el formulario de inicio de sesión
    Entonces ve el aviso de error "Credenciales incorrectas."
    Y permanece en la página de inicio de sesión

    @CN02
    Ejemplos: Contraseña incorrecta
      | id   | clase                                      | correo               | contrasena |
      | CN02 | correo registrado y contraseña incorrecta  | admin@sigesta.com    | hola123    |

    @CN03
    Ejemplos: Correo no registrado
      | id   | clase                                      | correo               | contrasena |
      | CN03 | correo no registrado                       | noexiste@sigesta.com | password   |

  @particion @CN04
  Escenario: CN04 Partición inválida - correo y contraseña vacíos
    # El formulario tiene noValidate: el navegador no bloquea el envío y responde el backend (422)
    Cuando deja vacíos el correo y la contraseña
    Y envía el formulario de inicio de sesión
    Entonces ve el aviso de error "Revise los datos ingresados."
    Y ve bajo el correo el mensaje "El correo electrónico es obligatorio."
    Y ve bajo la contraseña el mensaje "La contraseña es obligatoria."
    Y permanece en la página de inicio de sesión

  # ------------------------------------------------------------------
  # Adivinanza de errores: búsqueda de lotes en Trazabilidad
  # ------------------------------------------------------------------

  @adivinanza @CN05
  Escenario: CN05 Lote de insumo existente muestra la trazabilidad hacia adelante
    Dado que inició sesión con el correo "admin@sigesta.com" y la contraseña "password"
    Y navega al módulo "Trazabilidad" desde el menú lateral
    Cuando busca el lote "LEC-LV-2609"
    Entonces ve la trazabilidad "Hacia adelante" del lote "LEC-LV-2609"
    Y no se muestra ningún aviso de error

  @adivinanza @CN06
  Escenario: CN06 Lote inexistente informa que no hay resultados sin mostrar trazabilidad
    Dado que inició sesión con el correo "admin@sigesta.com" y la contraseña "password"
    Y navega al módulo "Trazabilidad" desde el menú lateral
    Cuando busca el lote "ZZZ-0000"
    Entonces ve el mensaje informativo "No se encontraron lotes con ese código."
    Y no se muestra la trazabilidad "Hacia adelante"
    Y no se muestra ningún aviso de error

  @adivinanza @CN07
  Escenario: CN07 Código parcial muestra una lista de lotes para elegir
    Dado que inició sesión con el correo "admin@sigesta.com" y la contraseña "password"
    Y navega al módulo "Trazabilidad" desde el menú lateral
    Cuando busca el lote "LEC"
    Entonces ve una lista con al menos 2 lotes para elegir
    Y la lista incluye el lote "LEC-LV-2609"
    Y no se muestra la trazabilidad "Hacia adelante"

  # ------------------------------------------------------------------
  # Valores límite: horizonte de Predicción de demanda (dominio 1..12)
  # ------------------------------------------------------------------

  @limites @CN08
  Escenario: CN08 El selector de horizonte ofrece exactamente los valores permitidos
    Dado que inició sesión con el correo "admin@sigesta.com" y la contraseña "password"
    Y navega al módulo "Predicción de demanda" desde el menú lateral
    Entonces el selector de horizonte ofrece exactamente los meses "1, 2, 3, 6, 12"
    Y el horizonte seleccionado por defecto es de 3 meses

  @limites
  Esquema del escenario: <id> Horizonte en el valor límite <limite> (<meses> mes/es)
    Dado que inició sesión con el correo "admin@sigesta.com" y la contraseña "password"
    Y navega al módulo "Predicción de demanda" desde el menú lateral
    Y el modelo termina de calcular sin mostrar errores
    Cuando selecciona un horizonte de <meses> meses
    Entonces la proyección de ventas muestra <meses> meses
    Y ve las secciones "Desempeño del modelo" y "Proyección de ventas"
    Y no se muestra ningún aviso de error

    @CN09
    Ejemplos: Límite inferior
      | id   | limite | meses |
      | CN09 | mínimo | 1     |

    @CN10
    Ejemplos: Límite superior
      | id   | limite | meses |
      | CN10 | máximo | 12    |

  # ------------------------------------------------------------------
  # Tabla de decisión: rol del usuario -> acceso a "Administración"
  #   | Rol      | Grupo "Administración" en el menú | Ruta /admin/* por URL |
  #   | admin    | visible con 6 módulos             | permitida             |
  #   | operador | oculto                            | Acceso restringido    |
  # ------------------------------------------------------------------

  @decision
  Esquema del escenario: <id> Menú lateral para el rol <rol>
    Dado que inició sesión con el correo "<correo>" y la contraseña "password"
    Entonces el encabezado muestra el rol "<rol_visible>"
    Y la sección "Administración" del menú lateral está <estado>
    Y los módulos de "Administración" son "<modulos>"

    @CN11
    Ejemplos: Administrador
      | id   | rol      | correo               | rol_visible   | estado  | modulos                                                      |
      | CN11 | admin    | admin@sigesta.com    | Administrador | visible | Insumos, Productos, Recetas, Proveedores, Clientes, Usuarios |

    @CN12
    Ejemplos: Operador
      | id   | rol      | correo               | rol_visible   | estado  | modulos                                                      |
      | CN12 | operador | operador@sigesta.com | Operador      | oculta  | ninguno                                                      |

  @decision @CN13
  Escenario: CN13 El operador no puede abrir una ruta de administración por URL directa
    Dado que inició sesión con el correo "operador@sigesta.com" y la contraseña "password"
    Cuando abre directamente la dirección "/admin/usuarios"
    Entonces ve la página "Acceso restringido"
    Y el mensaje indica "Esta sección requiere el rol Administrador. Su rol actual es Operador."
    Y no se muestra el contenido de administración
