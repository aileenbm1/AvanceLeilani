package com.leilani.avance

import java.time.DayOfWeek

object PlanData {

    private fun fi(name: String, qty: String, grams: Double?, kcal: Double, p: Double, c: Double, f: Double) =
        FoodItem(name, qty, grams, kcal, p, c, f)

    private val vegComida = fi("Vegetales mixtos", "cebolla, jitomate, espinacas, champiñones, chile", null, 25.0, 1.5, 5.0, 0.2)

    // Calorías y macros estimados con tablas de alimentos (carnes pesadas en crudo).
    fun plan1() = DietPlan(
        name = "Plan de alimentación #1",
        startDate = "2026-12-15",
        targets = Targets(kcal = 1650, p = 150, c = 175, f = 30, waterMl = 2600, refeedsPerMonth = 4),
        meals = listOf(
            MealSlot(
                "post", "Post entreno", "Post", trainingOnly = true,
                options = listOf(
                    MealOption(
                        "Opción 1 · Pan con plátano", listOf(
                            fi("Pan blanco tostado", "1 pieza", null, 70.0, 2.3, 13.0, 1.0),
                            fi("Plátano mediano", "1/2 pieza", null, 53.0, 0.6, 13.5, 0.2),
                            fi("Miel de abeja", "25 g", 25.0, 76.0, 0.1, 20.6, 0.0),
                            fi("Café americano", "libre", null, 0.0, 0.0, 0.0, 0.0),
                        )
                    ),
                    MealOption(
                        "Opción 2 · Camote morado", listOf(
                            fi("Camote morado", "200 g", 200.0, 172.0, 3.2, 40.0, 0.2),
                            fi("Miel de abeja", "15 g", 15.0, 46.0, 0.0, 12.4, 0.0),
                            fi("Café americano", "libre", null, 0.0, 0.0, 0.0, 0.0),
                        )
                    ),
                )
            ),
            MealSlot(
                "desayuno", "Desayuno", "10:00",
                options = listOf(
                    MealOption(
                        "Huevo con claras", listOf(
                            fi("Huevo entero", "1 pieza", null, 72.0, 6.3, 0.4, 4.8),
                            fi("Queso mozzarella", "25 g", 25.0, 75.0, 5.5, 0.6, 5.6),
                            fi("Claras de huevo", "140 g", 140.0, 73.0, 15.3, 1.0, 0.3),
                            fi("Vegetales mixtos", "cebolla, jitomate, chile, espinacas, champiñones", null, 25.0, 1.5, 5.0, 0.2),
                            fi("Tortillas de maíz (o 1/2 birote)", "3 piezas", null, 156.0, 4.0, 32.0, 2.0),
                        )
                    )
                )
            ),
            MealSlot(
                "comida2", "Comida #2", "14:00",
                options = listOf(
                    MealOption(
                        "Pollo con arroz o pasta", listOf(
                            fi("Pechuga de pollo (crudo)", "160 g", 160.0, 192.0, 36.0, 0.0, 4.0),
                            vegComida,
                            fi("Arroz o pasta (cocido)", "120 g", 120.0, 156.0, 3.5, 34.0, 0.4),
                        )
                    ),
                    MealOption(
                        "Camarones con arroz o pasta", listOf(
                            fi("Camarones (crudo)", "140 g", 140.0, 119.0, 28.0, 0.3, 1.5),
                            vegComida,
                            fi("Arroz o pasta (cocido)", "120 g", 120.0, 156.0, 3.5, 34.0, 0.4),
                        )
                    ),
                )
            ),
            MealSlot(
                "comida3", "Comida #3 · Batido", "18:00",
                options = listOf(
                    MealOption(
                        "Batido con fresas", listOf(
                            fi("Proteína ISO", "1 1/2 scoop", null, 165.0, 37.5, 1.5, 0.8),
                            fi("Cereal de arroz Nestum/Gerber", "30 g", 30.0, 117.0, 2.0, 25.5, 0.3),
                            fi("Fresas", "120 g", 120.0, 38.0, 0.8, 9.2, 0.4),
                            fi("Agua o leche de almendra sin azúcar", "libre", null, 0.0, 0.0, 0.0, 0.0),
                        )
                    ),
                    MealOption(
                        "Batido con blueberries", listOf(
                            fi("Proteína ISO", "1 1/2 scoop", null, 165.0, 37.5, 1.5, 0.8),
                            fi("Cereal de arroz Nestum/Gerber", "30 g", 30.0, 117.0, 2.0, 25.5, 0.3),
                            fi("Blueberries", "70 g", 70.0, 40.0, 0.5, 10.1, 0.2),
                            fi("Agua o leche de almendra sin azúcar", "libre", null, 0.0, 0.0, 0.0, 0.0),
                        )
                    ),
                )
            ),
            MealSlot(
                "cena", "Cena", "22:00",
                options = listOf(
                    MealOption(
                        "Opción 1 · Sándwich", listOf(
                            fi("Pan integral Oroweat", "2 rebanadas", null, 160.0, 8.0, 28.0, 2.0),
                            fi("Queso Philadelphia", "30 g", 30.0, 70.0, 1.5, 1.5, 6.5),
                            fi("Pechuga de pollo (crudo)", "160 g", 160.0, 192.0, 36.0, 0.0, 4.0),
                            fi("Ensalada mixta", "lechuga, espinaca, cebolla, jitomate, jalapeño", null, 20.0, 1.2, 4.0, 0.2),
                            fi("Catsup sin azúcar y mostaza", "al gusto", null, 5.0, 0.0, 1.0, 0.0),
                        )
                    ),
                    MealOption(
                        "Opción 2 · Arrachera", listOf(
                            fi("Arrachera marinada (crudo)", "200 g", 200.0, 300.0, 42.0, 2.0, 14.0),
                            fi("Vegetales mixtos", "cebolla, jitomate, chile, ejotes, espárragos, brócoli, calabacitas", null, 40.0, 2.5, 8.0, 0.3),
                            fi("Piña", "120 g", 120.0, 60.0, 0.6, 15.0, 0.1),
                            fi("Tortillas de maíz", "2 piezas", null, 104.0, 2.7, 21.3, 1.3),
                        )
                    ),
                )
            ),
        ),
        supplements = listOf(
            Supplement("creatina", "Creatina", "10 g", "Desayuno"),
            Supplement("vitc", "Vitamina C efervescente", "1 g en 200–300 ml de agua", "Mañana"),
            Supplement("omega_am", "Omega 3", "2 cápsulas", "Mañana, después de comer"),
            Supplement("omega_pm", "Omega 3", "2 cápsulas", "Noche, después de comer"),
            Supplement("magnesio", "Magnesio glicinato", "4 cápsulas", "Noche"),
            Supplement("pre", "Pre entreno Lipocide", "1 scoop en 200–300 ml", "20 min antes de entrenar", trainingOnly = true),
            Supplement("electro", "Electrolitos", "1 tableta + 1 L de agua", "Durante pesas", trainingOnly = true),
        ),
        notes = listOf(
            "Por la mañana solo café o té verde, con o sin stevia.",
            "Cocina con aceite de coco, aguacate o canola.",
            "Licuados: leche de almendra vainilla sin azúcar, hielo y canela al gusto.",
            "Las porciones de carne se pesan en crudo.",
            "Refeed: 4 por mes.",
            "La sal no está restringida. Se permite stevia.",
            "Agua: mínimo 1 L por cada 25 kg de peso corporal.",
            "Agua de limón, jamaica, alfalfa, pepino, café americano y té son libres.",
            "Comer en los horarios: no brincar ni juntar comidas.",
            "Avisa a tu coach si algún alimento no te cae bien.",
        ),
    )

    // ---------------- Rutina ----------------

    private val hyperKeys = listOf(
        "Cada ejercicio es individual, sin biseries ni triseries.",
        "Serie 1: 15–20 reps fluidas, de preparación.",
        "Serie 2: 8–12 reps efectivas, negativa lenta y positiva explosiva.",
        "Serie 3: 8–12 reps efectivas + DROP SET x2 (baja el peso 2 veces, 6–8 reps más cada vez, sin descanso).",
        "Descanso: 90 segundos entre series.",
    )

    private val hyperSets = listOf(
        SetTemplate("S1 fluida", "15–20"),
        SetTemplate("S2 efectiva", "8–12"),
        SetTemplate("S3 efectiva", "8–12"),
        SetTemplate("Drop 1", "6–8", drop = true),
        SetTemplate("Drop 2", "6–8", drop = true),
    )

    private fun hx(id: String, name: String, tip: String, note: String? = null, sets: List<SetTemplate> = hyperSets) =
        Exercise(id, name, tip, sets, note)

    private fun sets(n: Int, target: String) = (1..n).map { SetTemplate("Set $it", target) }

    private val martes = TrainingDay(
        "Cuádriceps · Femoral", "🟢", "Martes · Hipertrofia", hyperKeys, 90,
        listOf(
            Block(
                "Cuádriceps", "4 ejercicios individuales", listOf(
                    hx("ma_ext", "Extensión de cuádriceps en máquina", "Aprieta 2 segundos arriba en cada repetición, no rebotes abajo."),
                    hx("ma_prensa", "Prensa inclinada (pies bajos y juntos)", "Rodillas siguen la línea del pie; controla el fondo y no bloquees arriba.",
                        "No levantes la cadera al bajar; mantenla pegada al respaldo para no cargar la zona lumbar."),
                    hx("ma_hack", "Sentadilla hack", "Espalda totalmente apoyada, empuja con cuádriceps, no con glúteo."),
                    hx("ma_desplantes", "Desplantes caminando con mancuernas", "Torso vertical y paso firme; no te inclines al frente.",
                        "Cuenta pasos por pierna. Drop set: 6–8 pasos más en cada reducción."),
                )
            ),
            Block(
                "Femoral + aductor", "3 ejercicios individuales", listOf(
                    hx("ma_curl", "Curl femoral acostado", "Cadera pegada al banco, no arquees la espalda."),
                    hx("ma_rumano", "Peso muerto rumano (barra o mancuernas)", "Espalda neutra, cadera atrás, siente el estiramiento del femoral."),
                    hx("ma_aductor", "Aductor en máquina (cerrar piernas)", "Aprieta fuerte al cerrar y controla el regreso; no choques placas."),
                )
            ),
        ),
        cardio = true,
    )

    private val sabado = TrainingDay(
        "Cuádriceps · Femoral", "🟠", "Sábado · Hipertrofia", hyperKeys, 90,
        listOf(
            Block(
                "Cuádriceps", "4 ejercicios individuales", listOf(
                    hx("sa_sentadilla", "Sentadilla en Smith o péndulo", "Torso estable, baja hasta donde controles la pelvis; empuja con cuádriceps sin bloquear arriba."),
                    hx("sa_prensa", "Prensa horizontal (pies medios y juntos)", "Rodillas siguen la línea del pie y la espalda siempre pegada al respaldo."),
                    hx("sa_bulgara", "Zancada búlgara con mancuernas", "Torso erguido; el talón delantero manda para cargar cuádriceps.", "Reps por pierna."),
                    hx("sa_ext_uni", "Extensión de cuádriceps unilateral", "Aprieta 2 segundos arriba y controla la bajada; nada de rebotes."),
                )
            ),
            Block(
                "Femoral + aductor", "3 ejercicios individuales", listOf(
                    hx("sa_curl", "Curl femoral sentado", "Espalda bien apoyada y cadera fija para aislar femoral."),
                    hx("sa_buenosdias", "Buenos días en máquina de sentadilla perfecta", "Espalda neutra y cadera atrás; siente el femoral, no la zona lumbar."),
                    hx("sa_aductor", "Máquina de aductor (cerrar)", "Aprieta fuerte al cerrar y controla el regreso; no choques placas."),
                )
            ),
        ),
        cardio = true,
    )

    private val jueves = TrainingDay(
        "Glúteo", "🟣", "Jueves · Hipertrofia", hyperKeys, 90,
        listOf(
            Block(
                "Glúteo", "6 ejercicios individuales", listOf(
                    hx("ju_hip", "Hip thrust con barra o en máquina", "Barbilla al pecho, retroversión pélvica y aprieta 2 segundos arriba."),
                    hx("ju_sumo", "Sentadilla sumo con barra olímpica", "Pies abiertos, puntas afuera; empuja con talones y torso erguido."),
                    hx("ju_rumano", "Peso muerto rumano con barra o mancuernas", "Cadera atrás, espalda neutra; sube empujando con glúteo."),
                    hx("ju_reverse", "Desplante largo atrás en Smith (pie en step)", "Paso largo atrás, torso un poco inclinado; el talón delantero manda.",
                        "Pie delantero sobre un step, intercalando piernas."),
                    hx(
                        "ju_aductor_inc", "Máquina de aductor inclinada", "Torso inclinado todo el movimiento para cargar glúteo; aprieta sin chocar placas.",
                        "Drop set: 8–10 reps más en cada reducción.",
                        listOf(
                            SetTemplate("S1 fluida", "30"),
                            SetTemplate("S2 efectiva", "15–20"),
                            SetTemplate("S3 efectiva", "15–20"),
                            SetTemplate("Drop 1", "8–10", drop = true),
                            SetTemplate("Drop 2", "8–10", drop = true),
                        )
                    ),
                    hx("ju_patada", "Patada lateral con cable (glúteo medio)", "Punta del pie un poco hacia adentro; cadera fija, se mueve la pierna."),
                )
            )
        ),
        cardio = true,
    )

    private fun superior(prefix: String, emoji: String, day: String) = TrainingDay(
        "Tren superior · Pantorrilla · Abdomen", emoji, "$day · Mantenimiento",
        listOf(
            "Mantener masa y forma del tren superior, sin buscar hipertrofia arriba.",
            "RIR 2–3: nunca al fallo en tren superior. Cargas moderadas.",
            "Todo 12–15 reps. Técnica antes que peso.",
            "Descanso 60 s entre triseries.",
            "Abdomen ANTES de entrenar.",
        ),
        60,
        listOf(
            Block(
                "Abdomen · Biserie 1", "3 sets · antes de entrenar", listOf(
                    Exercise("ab_crunch", "Crunch con soga", "Exhala fuerte al bajar y redondea la columna.", sets(3, "12–15")),
                    Exercise("ab_plancha", "Plancha", "Retroversión pélvica, ombligo adentro y glúteos apretados.", sets(3, "60 s"), timeBased = true),
                )
            ),
            Block(
                "Abdomen · Biserie 2", "3 sets", listOf(
                    Exercise("ab_rodillo", "Rodillo abdominal", "Baja solo hasta donde el core siga firme, sin arquear la lumbar.", sets(3, "10–20")),
                    Exercise("ab_colgado", "Elevaciones colgado", "Eleva la cadera al final, no solo las piernas; sin balanceo.", sets(3, "15–25")),
                )
            ),
            Block(
                "Triserie 1 · Hombro", "2 sets", listOf(
                    Exercise("ts_press_mancuernas", "Press con mancuernas sentado", "Baja controlado y sube sin bloquear codos.", sets(2, "12–15")),
                    Exercise("ts_laterales", "Elevaciones laterales sentado", "Inicia con el codo y controla la bajada 2–3 s.", sets(2, "12–15")),
                    Exercise("ts_frontal", "Elevación frontal con barra, agarre supino", "Abdomen firme y glúteos activos para evitar balanceo.", sets(2, "12–15")),
                )
            ),
            Block(
                "Triserie 2 · Espalda alta", "2 sets", listOf(
                    Exercise("ts_jalon", "Jalón al pecho agarre neutro", "Lleva codos abajo y atrás; no jales con brazos.", sets(2, "12–15")),
                    Exercise("ts_remo", "Remo en máquina o polea baja", "Pausa 1 s atrás apretando escápulas.", sets(2, "12–15")),
                    Exercise("ts_pajaros", "Pájaros con mancuernas inclinado", "Brazos semiflexionados, recorrido corto y tensión continua.", sets(2, "12–15")),
                )
            ),
            Block(
                "Triserie 3 · Pecho ligero", "2 sets", listOf(
                    Exercise("ts_press_maquina", "Press en máquina agarre medio", "Tensión continua, sin bloquear codos.", sets(2, "12–15")),
                    Exercise("ts_aperturas", "Aperturas en máquina o pec-deck", "Junta sin chocar placas y regresa lento.", sets(2, "12–15")),
                    Exercise("ts_pullover", "Pullover en polea alta con soga", "Costillas abajo, siente dorsal, no tríceps.", sets(2, "12–15")),
                )
            ),
            Block(
                "Triserie 4 · Brazos", "2 sets", listOf(
                    Exercise("ts_curl_barra", "Curl con barra recta", "Negativa lenta, codos fijos, sin impulso.", sets(2, "12–15")),
                    Exercise("ts_triceps", "Extensión de tríceps en polea con cuerda", "Abre la cuerda al final y aprieta 1 s.", sets(2, "12–15")),
                    Exercise("ts_martillo", "Curl martillo alternado", "Control total, sin subir hombros.", sets(2, "12–15 por lado")),
                )
            ),
            Block(
                "Pantorrilla · Biserie", "3 sets", listOf(
                    Exercise("ts_costurera", "Costurera", "Empuja con el metatarso y aprieta fuerte arriba.", sets(3, "12–15"),
                        "Baja lento, sube explosivo, sostén 2 s arriba. Última rep: isométrico 20–30 s arriba."),
                    Exercise("ts_pantorrilla_pie", "Pantorrilla de pie en máquina o Smith", "Rodillas extendidas, sin rebotes.", sets(3, "12–15"),
                        "Sostén 2 s arriba. Al terminar: estiramiento 20–30 s abajo."),
                )
            ),
        ),
        cardio = false,
    )

    private val lunes = superior("lu", "🔵", "Lunes")
    private val viernes = superior("vi", "🔴", "Viernes")

    fun dayFor(dow: DayOfWeek): TrainingDay? = when (dow) {
        DayOfWeek.MONDAY -> lunes
        DayOfWeek.TUESDAY -> martes
        DayOfWeek.THURSDAY -> jueves
        DayOfWeek.FRIDAY -> viernes
        DayOfWeek.SATURDAY -> sabado
        else -> null
    }

    fun isTraining(dow: DayOfWeek) = dayFor(dow) != null

    fun allExercises(): List<Exercise> =
        DayOfWeek.values().mapNotNull { dayFor(it) }.flatMap { it.exercises }.distinctBy { it.id }

    fun exercise(id: String) = allExercises().firstOrNull { it.id == id }
}
