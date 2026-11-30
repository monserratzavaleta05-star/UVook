package mx.uv.catalogo.data.seed

import mx.uv.catalogo.data.local.entity.EjemplarEntity
import mx.uv.catalogo.data.local.entity.RegistroEntity

object SeedData {

    val registros: List<RegistroEntity> = listOf(
        // --- 10 LIBROS ---
        RegistroEntity(
            id = 1,
            titulo = "Programación con Kotlin para aplicaciones móviles",
            autor = "Jiménez Hernández, Carlos Alberto",
            editorial = "Editorial Universidad Veracruzana",
            anio = 2023,
            tipoItem = "Libro",
            signatura = "QA76.73 .J56 2023",
            isbn = "978-607-502-912-2",
            issn = "",
            serie = "Serie Ingeniería y Tecnología",
            idioma = "Español",
            resumen = "Manual introductorio y práctico sobre desarrollo de software en Kotlin, programación orientada a objetos, corrutinas y buenas prácticas en Android.",
            temas = "Kotlin (Lenguaje de programación);Desarrollo de aplicaciones móviles;Programación orientada a objetos;Ingeniería de software",
            fechaAdquisicion = "2026-11-12",
            popularidad = 95
        ),
        RegistroEntity(
            id = 2,
            titulo = "Historia mínima de Veracruz",
            autor = "Blázquez Domínguez, Carmen",
            editorial = "El Colegio de México",
            anio = 2016,
            tipoItem = "Libro",
            signatura = "F1371 .B53 2016",
            isbn = "978-607-462-884-5",
            issn = "",
            serie = "Historias Mínimas",
            idioma = "Español",
            resumen = "Recorrido histórico por los procesos sociales, económicos y políticos que definieron al estado de Veracruz desde la época prehispánica hasta el siglo XXI.",
            temas = "Veracruz (México) - Historia;Culturas prehispánicas;Historia regional de México",
            fechaAdquisicion = "2021-04-18",
            popularidad = 88
        ),
        RegistroEntity(
            id = 3,
            titulo = "Derecho constitucional mexicano contemporáneo",
            autor = "Carpizo Mac Gregor, Jorge",
            editorial = "Porrúa",
            anio = 2019,
            tipoItem = "Libro",
            signatura = "KGF2921 .C37 2019",
            isbn = "978-607-09-3120-4",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Análisis sistemático de la Constitución Política de los Estados Unidos Mexicanos, división de poderes, derechos humanos y control de convencionalidad.",
            temas = "Derecho constitucional - México;Derechos humanos;Control constitucional;Teoría del Estado",
            fechaAdquisicion = "2022-08-09",
            popularidad = 91
        ),
        RegistroEntity(
            id = 4,
            titulo = "Anatomía humana con orientación clínica",
            autor = "Moore, Keith L.",
            editorial = "Wolters Kluwer",
            anio = 2022,
            tipoItem = "Libro",
            signatura = "QM23.2 .M66 2022",
            isbn = "978-84-18892-14-1",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Obra de referencia para estudiantes de ciencias de la salud que integra el estudio anatómico regional con casos clínicos y diagnóstico por imagen.",
            temas = "Anatomía humana;Anatomía clínica;Medicina - Estudio y enseñanza",
            fechaAdquisicion = "2026-10-28",
            popularidad = 98
        ),
        RegistroEntity(
            id = 5,
            titulo = "Los pueblos indígenas del Golfo de México: etnografía y patrimonio",
            autor = "Báez-Jorge, Félix",
            editorial = "Editorial Universidad Veracruzana",
            anio = 2014,
            tipoItem = "Libro",
            signatura = "F1219.1 .V47 B34 2014",
            isbn = "978-607-502-345-8",
            issn = "",
            serie = "Biblioteca Universidad Veracruzana",
            idioma = "Español",
            resumen = "Estudio antropológico sobre cosmovisión, ritualidad y organización comunitaria de los pueblos totonaca, nahua y popoluca de Veracruz.",
            temas = "Antropología cultural;Pueblos indígenas - Veracruz;Etnografía;Patrimonio cultural",
            fechaAdquisicion = "2020-02-14",
            popularidad = 76
        ),
        RegistroEntity(
            id = 6,
            titulo = "Clean Architecture: A Craftsman's Guide to Software Structure and Design",
            autor = "Martin, Robert C.",
            editorial = "Prentice Hall",
            anio = 2017,
            tipoItem = "Libro",
            signatura = "QA76.758 .M37 2017",
            isbn = "978-0-13-449416-6",
            issn = "",
            serie = "Robert C. Martin Series",
            idioma = "Inglés",
            resumen = "Principios universales de arquitectura de software orientados a la mantenibilidad, separación de capas, independencia de frameworks y pruebas.",
            temas = "Arquitectura de software;Diseño de sistemas;Ingeniería de software;Patrones de diseño",
            fechaAdquisicion = "2023-03-22",
            popularidad = 90
        ),
        RegistroEntity(
            id = 7,
            titulo = "La noche de Tlatelolco: testimonios de historia oral",
            autor = "Poniatowska, Elena",
            editorial = "Ediciones Era",
            anio = 1998,
            tipoItem = "Libro",
            signatura = "F1235.5 .P66 1998",
            isbn = "978-968-411-425-8",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Crónica coral que reúne voces estudiantiles, testimonios familiares y documentos sobre el movimiento estudiantil mexicano de 1968.",
            temas = "Movimiento estudiantil de 1968 - México;Historia oral;Crónica periodística;Literatura mexicana",
            fechaAdquisicion = "2019-10-03",
            popularidad = 84
        ),
        RegistroEntity(
            id = 8,
            titulo = "Les règles de la méthode sociologique",
            autor = "Durkheim, Émile",
            editorial = "Presses Universitaires de France",
            anio = 1986,
            tipoItem = "Libro",
            signatura = "HM24 .D96 1986",
            isbn = "978-2-13-040051-6",
            issn = "",
            serie = "Quadrige",
            idioma = "Francés",
            resumen = "Texto fundacional de la sociología moderna que define los hechos sociales y establece los criterios metodológicos para su investigación científica.",
            temas = "Sociología - Metodología;Teoría sociológica;Hechos sociales",
            fechaAdquisicion = "2018-09-17",
            popularidad = 62
        ),
        RegistroEntity(
            id = 9,
            titulo = "Fundamentos de bases de datos relacionales y SQL",
            autor = "Silberschatz, Abraham",
            editorial = "McGraw-Hill",
            anio = 2021,
            tipoItem = "Libro",
            signatura = "QA76.9 .D3 S55 2021",
            isbn = "978-84-486-2055-4",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Tratado integral sobre modelado entidad-relación, normalización, álgebra relacional, transacciones ACID y optimización de consultas.",
            temas = "Bases de datos relacionales;SQL (Lenguaje de programación);Modelado de datos;Sistemas de gestión",
            fechaAdquisicion = "2026-11-04",
            popularidad = 87
        ),
        RegistroEntity(
            id = 10,
            titulo = "Ecología de arrecifes coralinos en el Golfo de México",
            autor = "Tunnell, John W.",
            editorial = "Texas A&M University Press",
            anio = 2007,
            tipoItem = "Libro",
            signatura = "QH95.8 .T86 2007",
            isbn = "978-1-58544-546-2",
            issn = "",
            serie = "Harte Research Institute Series",
            idioma = "Inglés",
            resumen = "Compendio científico sobre biodiversidad, dinámica ecológica y conservación de los sistemas arrecifales del Sistema Arrecifal Veracruzano.",
            temas = "Arrecifes coralinos;Biología marina;Ecología - Golfo de México;Conservación ambiental",
            fechaAdquisicion = "2022-05-30",
            popularidad = 71
        ),

        // --- 4 TESIS ---
        RegistroEntity(
            id = 11,
            titulo = "Arquitectura móvil offline-first para bibliotecas universitarias en Android",
            autor = "Mendoza Vázquez, Laura Patricia",
            editorial = "Universidad Veracruzana. Facultad de Estadística e Informática",
            anio = 2024,
            tipoItem = "Tesis",
            signatura = "QA76.76 .A65 M46 2024",
            isbn = "",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Tesis de licenciatura que propone el diseño e implementación de un catálogo bibliotecario local con sincronización diferida y búsqueda facetada.",
            temas = "Aplicaciones Android;Bibliotecas universitarias;Sistemas offline;Tesis - Informática",
            fechaAdquisicion = "2026-11-19",
            popularidad = 82
        ),
        RegistroEntity(
            id = 12,
            titulo = "Prevalencia de hipertensión arterial en adultos mayores de la zona Xalapa",
            autor = "Ramírez Cortina, Diego Alejandro",
            editorial = "Universidad Veracruzana. Facultad de Medicina",
            anio = 2023,
            tipoItem = "Tesis",
            signatura = "RC685 .H8 R36 2023",
            isbn = "",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Estudio observacional transversal sobre factores de riesgo cardiovascular y adherencia terapéutica en clínicas de primer nivel en Xalapa.",
            temas = "Hipertensión arterial;Salud pública - Veracruz;Geriatría;Tesis - Medicina",
            fechaAdquisicion = "2024-06-11",
            popularidad = 74
        ),
        RegistroEntity(
            id = 13,
            titulo = "Análisis jurídico del amparo directo en materia laboral tras la reforma de 2019",
            autor = "Solís Domínguez, Mariana",
            editorial = "Universidad Veracruzana. Facultad de Derecho",
            anio = 2022,
            tipoItem = "Tesis",
            signatura = "KGF2701 .S65 2022",
            isbn = "",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Investigación de posgrado acerca de la oralidad, los tribunales laborales y la procedencia del juicio de amparo en el nuevo modelo de justicia laboral.",
            temas = "Juicio de amparo;Derecho laboral - México;Reforma laboral;Tesis - Derecho",
            fechaAdquisicion = "2023-11-08",
            popularidad = 68
        ),
        RegistroEntity(
            id = 14,
            titulo = "Iconografía olmeca en esculturas monumentales del sur de Veracruz",
            autor = "Cruz Castellanos, Héctor Manuel",
            editorial = "Universidad Veracruzana. Instituto de Antropología",
            anio = 2015,
            tipoItem = "Tesis",
            signatura = "F1219.8 .O56 C78 2015",
            isbn = "",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Estudio arqueológico comparativo de motivos simbólicos en monumentos pétreos de San Lorenzo Tenochtitlán y Tres Zapotes.",
            temas = "Cultura olmeca;Arqueología - Veracruz;Iconografía prehispánica;Tesis - Antropología",
            fechaAdquisicion = "2020-09-25",
            popularidad = 64
        ),

        // --- 3 RECURSOS ELECTRÓNICOS ---
        RegistroEntity(
            id = 15,
            titulo = "Guía práctica de Jetpack Compose y Material Design 3",
            autor = "Morales Paredes, Fernando",
            editorial = "Biblioteca Digital UV",
            anio = 2024,
            tipoItem = "Recurso electrónico",
            signatura = "QA76.73 .M67 2024",
            isbn = "978-607-502-990-0",
            issn = "",
            serie = "Cuadernos Digitales de Cómputo",
            idioma = "Español",
            resumen = "Libro electrónico interactivo sobre interfaces declarativas, manejo de estado con StateFlow, navegación y accesibilidad en Material 3.",
            temas = "Jetpack Compose;Diseño de interfaces;Android;Recursos electrónicos",
            fechaAdquisicion = "2026-11-22",
            popularidad = 93
        ),
        RegistroEntity(
            id = 16,
            titulo = "Atlas digital de flora endémica del bosque mesófilo de montaña",
            autor = "Castillo Campos, Gonzalo",
            editorial = "Instituto de Ecología y UV",
            anio = 2020,
            tipoItem = "Recurso electrónico",
            signatura = "QK211 .C37 2020",
            isbn = "978-607-502-710-4",
            issn = "",
            serie = "",
            idioma = "Español",
            resumen = "Catálogo electrónico ilustrado con fichas taxonómicas, distribución altitudinal y estado de conservación de especies del centro de Veracruz.",
            temas = "Bosque mesófilo de montaña;Botánica - Veracruz;Biodiversidad;Recursos electrónicos",
            fechaAdquisicion = "2022-01-19",
            popularidad = 79
        ),
        RegistroEntity(
            id = 17,
            titulo = "Introduction to Machine Learning for Healthcare Data",
            autor = "Johnson, Alistair E.",
            editorial = "Academic Digital Press",
            anio = 2023,
            tipoItem = "Recurso electrónico",
            signatura = "R859.7 .A78 J64 2023",
            isbn = "978-1-952100-44-4",
            issn = "",
            serie = "Digital Health Monographs",
            idioma = "Inglés",
            resumen = "Recurso electrónico orientado a modelos predictivos clínicos, validación de algoritmos médicos, sesgos y ética de datos en salud.",
            temas = "Aprendizaje automático;Informática médica;Ciencia de datos;Recursos electrónicos",
            fechaAdquisicion = "2024-09-02",
            popularidad = 85
        ),

        // --- 3 PUBLICACIONES PERIÓDICAS ---
        RegistroEntity(
            id = 18,
            titulo = "La Palabra y el Hombre: Revista de la Universidad Veracruzana",
            autor = "Universidad Veracruzana",
            editorial = "Editorial Universidad Veracruzana",
            anio = 2024,
            tipoItem = "Publicación periódica",
            signatura = "AP63 .P35 2024",
            isbn = "",
            issn = "0185-5727",
            serie = "Tercera época",
            idioma = "Español",
            resumen = "Revista cultural y académica de la Universidad Veracruzana dedicada a ensayos literarios, crítica artística, historia y pensamiento contemporáneo.",
            temas = "Literatura mexicana - Publicaciones periódicas;Cultura universitaria;Humanidades",
            fechaAdquisicion = "2025-02-10",
            popularidad = 80
        ),
        RegistroEntity(
            id = 19,
            titulo = "Revista Médica de la Universidad Veracruzana",
            autor = "Universidad Veracruzana. Instituto de Ciencias de la Salud",
            editorial = "Universidad Veracruzana",
            anio = 2023,
            tipoItem = "Publicación periódica",
            signatura = "R21 .R48 2023",
            isbn = "",
            issn = "1665-2827",
            serie = "",
            idioma = "Español",
            resumen = "Publicación semestral arbitrada que difunde artículos originales de investigación clínica, salud pública y reportes de casos médicos.",
            temas = "Medicina clínica - Publicaciones periódicas;Salud pública;Investigación médica",
            fechaAdquisicion = "2024-04-15",
            popularidad = 77
        ),
        RegistroEntity(
            id = 20,
            titulo = "Cahiers des Amériques Latines",
            autor = "Institut des Hautes Études de l'Amérique Latine",
            editorial = "Éditions de l'IHEAL",
            anio = 1995,
            tipoItem = "Publicación periódica",
            signatura = "F1401 .C34 1995",
            isbn = "",
            issn = "1141-7161",
            serie = "",
            idioma = "Francés",
            resumen = "Revista interdisciplinaria especializada en ciencias sociales, antropología, geografía y estudios políticos de América Latina.",
            temas = "América Latina - Ciencias sociales;Antropología regional;Publicaciones periódicas",
            fechaAdquisicion = "2019-06-27",
            popularidad = 58
        )
    )

    val ejemplares: List<EjemplarEntity> = listOf(
        // Registro 1 (3 ejemplares)
        EjemplarEntity(1, 1, "USBI Xalapa", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(2, 1, "USBI Veracruz", "General", "Ej. 2", "Prestado"),
        EjemplarEntity(3, 1, "Biblioteca Central", "Reserva", "Ej. 3", "Solo consulta"),

        // Registro 2 (2 ejemplares)
        EjemplarEntity(4, 2, "Biblioteca Central", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(5, 2, "USBI Xalapa", "Consulta", "Ej. 2", "Solo consulta"),

        // Registro 3 (3 ejemplares)
        EjemplarEntity(6, 3, "Facultad de Derecho", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(7, 3, "Facultad de Derecho", "Reserva", "Ej. 2", "Prestado"),
        EjemplarEntity(8, 3, "USBI Xalapa", "General", "Ej. 3", "Disponible"),

        // Registro 4 (2 ejemplares)
        EjemplarEntity(9, 4, "Facultad de Medicina", "Reserva", "Ej. 1", "Solo consulta"),
        EjemplarEntity(10, 4, "USBI Xalapa", "General", "Ej. 2", "Prestado"),

        // Registro 5 (2 ejemplares)
        EjemplarEntity(11, 5, "Instituto de Antropología", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(12, 5, "Biblioteca Central", "General", "Ej. 2", "Disponible"),

        // Registro 6 (2 ejemplares)
        EjemplarEntity(13, 6, "USBI Xalapa", "General", "Ej. 1", "Prestado"),
        EjemplarEntity(14, 6, "USBI Veracruz", "Reserva", "Ej. 2", "Disponible"),

        // Registro 7 (2 ejemplares)
        EjemplarEntity(15, 7, "Biblioteca Central", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(16, 7, "USBI Veracruz", "General", "Ej. 2", "Disponible"),

        // Registro 8 (1 ejemplar)
        EjemplarEntity(17, 8, "Biblioteca Central", "Consulta", "Ej. 1", "Solo consulta"),

        // Registro 9 (3 ejemplares)
        EjemplarEntity(18, 9, "USBI Xalapa", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(19, 9, "USBI Veracruz", "General", "Ej. 2", "Disponible"),
        EjemplarEntity(20, 9, "Biblioteca Central", "Reserva", "Ej. 3", "Prestado"),

        // Registro 10 (2 ejemplares)
        EjemplarEntity(21, 10, "USBI Veracruz", "General", "Ej. 1", "Disponible"),
        EjemplarEntity(22, 10, "USBI Xalapa", "Consulta", "Ej. 2", "Solo consulta"),

        // Registro 11 (1 ejemplar - Tesis)
        EjemplarEntity(23, 11, "USBI Xalapa", "Tesis", "Ej. 1", "Solo consulta"),

        // Registro 12 (2 ejemplares - Tesis)
        EjemplarEntity(24, 12, "Facultad de Medicina", "Tesis", "Ej. 1", "Solo consulta"),
        EjemplarEntity(25, 12, "Biblioteca Central", "Tesis", "Ej. 2", "Disponible"),

        // Registro 13 (1 ejemplar - Tesis)
        EjemplarEntity(26, 13, "Facultad de Derecho", "Tesis", "Ej. 1", "Solo consulta"),

        // Registro 14 (2 ejemplares - Tesis)
        EjemplarEntity(27, 14, "Instituto de Antropología", "Tesis", "Ej. 1", "Solo consulta"),
        EjemplarEntity(28, 14, "Biblioteca Central", "Tesis", "Ej. 2", "Disponible"),

        // Registro 15 (2 ejemplares - Recurso electrónico)
        EjemplarEntity(29, 15, "USBI Xalapa", "General", "Acceso 1", "Disponible"),
        EjemplarEntity(30, 15, "USBI Veracruz", "General", "Acceso 2", "Disponible"),

        // Registro 16 (1 ejemplar - Recurso electrónico)
        EjemplarEntity(31, 16, "Biblioteca Central", "Consulta", "Acceso 1", "Disponible"),

        // Registro 17 (2 ejemplares - Recurso electrónico)
        EjemplarEntity(32, 17, "Facultad de Medicina", "Consulta", "Acceso 1", "Disponible"),
        EjemplarEntity(33, 17, "USBI Xalapa", "General", "Acceso 2", "Disponible"),

        // Registro 18 (3 ejemplares - Publicación periódica)
        EjemplarEntity(34, 18, "Biblioteca Central", "Consulta", "Núm. 68", "Solo consulta"),
        EjemplarEntity(35, 18, "USBI Xalapa", "General", "Núm. 68", "Disponible"),
        EjemplarEntity(36, 18, "USBI Veracruz", "General", "Núm. 68", "Prestado"),

        // Registro 19 (2 ejemplares - Publicación periódica)
        EjemplarEntity(37, 19, "Facultad de Medicina", "Consulta", "Vol. 23", "Solo consulta"),
        EjemplarEntity(38, 19, "USBI Veracruz", "Consulta", "Vol. 23", "Solo consulta"),

        // Registro 20 (1 ejemplar - Publicación periódica)
        EjemplarEntity(39, 20, "Instituto de Antropología", "Consulta", "Núm. 19", "Solo consulta")
    )
}
