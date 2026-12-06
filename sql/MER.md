# Modelo entidad-relación

El script es `embotelladora_practica.sql`. La categoría de un producto determina sus atributos específicos. El detalle guarda el precio aplicado en el despacho como dato histórico.

```mermaid
erDiagram
    CLIENTE ||--o{ DESPACHO : solicita
    DESPACHO ||--o{ DETALLE_DESPACHO : incluye
    PRODUCTO ||--o{ DETALLE_DESPACHO : referencia
    CLIENTE {
        varchar rut PK
        varchar nombre
        varchar direccion
        varchar telefono
    }
    PRODUCTO {
        varchar codigo PK
        varchar nombre
        decimal precio
        int stock
        int volumen_ml
        varchar categoria
        decimal gasificacion
        varchar sabor
        decimal porcentaje_fruta
        boolean conservantes
        varchar tipo_agua
        varchar origen
    }
    DESPACHO {
        varchar numero PK
        date fecha
        varchar cliente_rut FK
        varchar estado
    }
    DETALLE_DESPACHO {
        varchar despacho_numero PK,FK
        varchar producto_codigo PK,FK
        int cantidad
        decimal precio_unitario
    }
```

Un despacho pendiente puede estar vacío mientras se prepara. La confirmación exige al menos un detalle y disponibilidad para todas sus líneas. El subtotal se calcula con la cantidad y el precio aplicado. La aplicación deriva el total y las unidades de sus detalles.
