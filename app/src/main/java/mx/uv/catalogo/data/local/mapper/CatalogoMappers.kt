package mx.uv.catalogo.data.local.mapper

import mx.uv.catalogo.data.local.entity.EjemplarEntity
import mx.uv.catalogo.data.local.entity.HistorialEntity
import mx.uv.catalogo.data.local.entity.RegistroConEjemplares
import mx.uv.catalogo.data.local.entity.RegistroEntity
import mx.uv.catalogo.domain.model.Ejemplar
import mx.uv.catalogo.domain.model.HistorialBusqueda
import mx.uv.catalogo.domain.model.Registro
import mx.uv.catalogo.domain.model.RegistroCompleto

fun RegistroEntity.toDomain(): Registro = Registro(
    id = id,
    titulo = titulo,
    autor = autor,
    editorial = editorial,
    anio = anio,
    tipoItem = tipoItem,
    signatura = signatura,
    isbn = isbn,
    issn = issn,
    serie = serie,
    idioma = idioma,
    resumen = resumen,
    temas = temas
        .split(";")
        .map { it.trim() }
        .filter { it.isNotEmpty() },
    fechaAdquisicion = fechaAdquisicion,
    popularidad = popularidad
)

fun Registro.toEntity(): RegistroEntity = RegistroEntity(
    id = id,
    titulo = titulo,
    autor = autor,
    editorial = editorial,
    anio = anio,
    tipoItem = tipoItem,
    signatura = signatura,
    isbn = isbn,
    issn = issn,
    serie = serie,
    idioma = idioma,
    resumen = resumen,
    temas = temas.joinToString(";"),
    fechaAdquisicion = fechaAdquisicion,
    popularidad = popularidad
)

fun EjemplarEntity.toDomain(): Ejemplar = Ejemplar(
    id = id,
    registroId = registroId,
    biblioteca = biblioteca,
    coleccion = coleccion,
    numeroEjemplar = numeroEjemplar,
    estado = estado
)

fun Ejemplar.toEntity(): EjemplarEntity = EjemplarEntity(
    id = id,
    registroId = registroId,
    biblioteca = biblioteca,
    coleccion = coleccion,
    numeroEjemplar = numeroEjemplar,
    estado = estado
)

fun RegistroConEjemplares.toDomain(): RegistroCompleto = RegistroCompleto(
    registro = registro.toDomain(),
    ejemplares = ejemplares.map { it.toDomain() }
)

fun HistorialEntity.toDomain(): HistorialBusqueda = HistorialBusqueda(
    id = id,
    fechaHora = fechaHora,
    descripcion = descripcion,
    consultaJson = consultaJson,
    totalResultados = totalResultados
)

fun HistorialBusqueda.toEntity(): HistorialEntity = HistorialEntity(
    id = id,
    fechaHora = fechaHora,
    descripcion = descripcion,
    consultaJson = consultaJson,
    totalResultados = totalResultados
)
