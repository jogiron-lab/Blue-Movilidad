# Modelo Entidad-Relación (MER) Normalizado - Blue Movilidad

El esquema relacional de **Blue Movilidad** está normalizado hasta **Tercera Forma Normal (3FN)**, evitando redundancias y valores nulos por subtipo mediante una estructura supertipo/subtipo.

```mermaid
erDiagram
    BUS ||--o{ VIAJE : "realiza"
    VIAJE ||--o| VIAJE_REGIONAL : "es_un"
    VIAJE ||--o| VIAJE_INTERURBANO : "es_un"

    BUS {
        int id_bus PK
        varchar patente UK
        varchar modelo
        int capacidad_asientos
        varchar nombre_conductor
    }

    VIAJE {
        int id_viaje PK
        int id_bus FK
        varchar tipo_viaje
        varchar origen
        varchar destino
        date fecha_salida
        decimal precio_base
        int pasajeros_vendidos
    }

    VIAJE_REGIONAL {
        int id_viaje PK, FK
        int paradas_intermedias
        boolean equipaje_extra
    }

    VIAJE_INTERURBANO {
        int id_viaje PK, FK
        int kilometros
        boolean servicio_cama
        boolean incluye_refrigerio
    }
```

## Justificación de Normalización
1. **1FN:** Todos los atributos son atómicos y cada tabla posee clave primaria definida.
2. **2FN:** No existen dependencias parciales; cada atributo no clave depende de toda la clave primaria de su tabla.
3. **3FN:** Los datos del bus y su conductor (`patente`, `modelo`, `capacidad_asientos`, `nombre_conductor`) residen en `bus` sin duplicarse en cada `viaje`, y los atributos específicos de cada modalidad se separan en `viaje_regional` y `viaje_interurbano`.

