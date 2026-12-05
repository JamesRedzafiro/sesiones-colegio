package com.sesiones.web.sessionplan.service;

import com.sesiones.web.sessionplan.dto.momentosDTO.MomentosDTO;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Motor pedagógico que genera contenido curricular real, riguroso y completo para la pizarra.
 * Diseñado específicamente para que el docente tenga la clase lista para dictar y copiar en la pizarra,
 * incluyendo teoría formal, fórmulas exactas con unidades y mínimo 2 problemas resueltos paso a paso.
 */
@Service
public class ContenidoCurricularPizarraService {

    public MomentosDTO generarClasePizarra(String area, String subarea, String grado, String nivel, String tema,
                                           String tInicio, String tDesarrollo, String tCierre,
                                           int parteActual, int totalPartes) {

        String temaNorm = normalizar(tema);
        String subareaNorm = normalizar(subarea);

        MomentosDTO dto = new MomentosDTO();
        dto.setInicioTiempo(tInicio != null && !tInicio.isBlank() ? tInicio : "15 min");
        dto.setDesarrolloTiempo(tDesarrollo != null && !tDesarrollo.isBlank() ? tDesarrollo : "60 min");
        dto.setCierreTiempo(tCierre != null && !tCierre.isBlank() ? tCierre : "15 min");

        // 0. FERIADOS / REPASO INSTITUCIONAL / VACACIONES
        if (temaNorm.contains("feriado") || temaNorm.contains("vacaciones") || temaNorm.contains("repaso") || temaNorm.contains("efemerides")) {
            construirFeriado(dto, tema, subarea, grado, parteActual, totalPartes);
            return dto;
        }

        // 1. FÍSICA
        if (subareaNorm.contains("fisica")) {
            if (temaNorm.contains("choque") || temaNorm.contains("colision")) {
                construirFisicaChoques(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("cinematica") || temaNorm.contains("mru") || temaNorm.contains("mruv") || temaNorm.contains("caida") || temaNorm.contains("parabolico")) {
                construirFisicaCinematica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("dinamica") || temaNorm.contains("newton") || temaNorm.contains("fuerza")) {
                construirFisicaDinamica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("estatica") || temaNorm.contains("equilibrio") || temaNorm.contains("torque") || temaNorm.contains("momento")) {
                construirFisicaEstatica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("trabajo") || temaNorm.contains("potencia") || temaNorm.contains("energia")) {
                construirFisicaTrabajoEnergia(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("hidrostatica") || temaNorm.contains("presion") || temaNorm.contains("pascal") || temaNorm.contains("arquimedes")) {
                construirFisicaHidrostatica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("electro") || temaNorm.contains("coulomb") || temaNorm.contains("circuito") || temaNorm.contains("ohm") || temaNorm.contains("electric")) {
                construirFisicaElectricidad(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("vector")) {
                construirFisicaVectores(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("termo") || temaNorm.contains("calor") || temaNorm.contains("temperatura")) {
                construirFisicaTermodinamica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("onda") || temaNorm.contains("sonido") || temaNorm.contains("acustica") || temaNorm.contains("optica") || temaNorm.contains("luz")) {
                construirFisicaOndasOptica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            construirFisicaGenerica(dto, tema, grado, parteActual, totalPartes);
            return dto;
        }

        // 2. ÁLGEBRA
        if (subareaNorm.contains("algebra")) {
            if (temaNorm.contains("funcion")) {
                construirAlgebraFunciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("logaritmo")) {
                construirAlgebraLogaritmos(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("exponente") || temaNorm.contains("potenciacion") || temaNorm.contains("radicacion")) {
                construirAlgebraLeyesExponentes(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("polinomio")) {
                construirAlgebraPolinomios(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("producto notable")) {
                construirAlgebraProductosNotables(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("division") || temaNorm.contains("horner") || temaNorm.contains("ruffini") || temaNorm.contains("resto") || temaNorm.contains("cociente notable")) {
                construirAlgebraDivision(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("factoriz")) {
                construirAlgebraFactorizacion(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("ecuacion") || temaNorm.contains("cuadratica") || temaNorm.contains("lineal")) {
                construirAlgebraEcuaciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("inecuacion") || temaNorm.contains("desigualdad")) {
                construirAlgebraInecuaciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("sistema")) {
                construirAlgebraSistemas(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            construirAlgebraGenerica(dto, tema, grado, parteActual, totalPartes);
            return dto;
        }

        // 3. QUÍMICA
        if (subareaNorm.contains("quimica")) {
            if (temaNorm.contains("balance") || temaNorm.contains("tanteo") || temaNorm.contains("redox")) {
                construirQuimicaBalanceEcuaciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("reaccion")) {
                construirQuimicaReacciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("estequiometria") || temaNorm.contains("mol") || temaNorm.contains("masa molar")) {
                construirQuimicaEstequiometria(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("atomo") || temaNorm.contains("atomica") || temaNorm.contains("cuantico")) {
                construirQuimicaAtomo(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("tabla periodica") || temaNorm.contains("periodica")) {
                construirQuimicaTablaPeriodica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("enlace")) {
                construirQuimicaEnlace(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("nomenclatura") || temaNorm.contains("oxido") || temaNorm.contains("acido") || temaNorm.contains("sal") || temaNorm.contains("hidroxido")) {
                construirQuimicaNomenclatura(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("gas") || temaNorm.contains("gases")) {
                construirQuimicaGases(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("solucion") || temaNorm.contains("molaridad")) {
                construirQuimicaSoluciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            construirQuimicaGenerica(dto, tema, grado, parteActual, totalPartes);
            return dto;
        }

        // 4. TRIGONOMETRÍA
        if (subareaNorm.contains("trigonometria")) {
            if (temaNorm.contains("analitica") || temaNorm.contains("recta") || temaNorm.contains("plano")) {
                construirTrigonometriaGeometriaAnalitica(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("sistema") || temaNorm.contains("angulo")) {
                construirTrigonometriaSistemasAngulares(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("razon") || temaNorm.contains("notable")) {
                construirTrigonometriaRazonesNotables(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            construirTrigonometriaGenerica(dto, tema, grado, parteActual, totalPartes);
            return dto;
        }

        // 5. ARITMÉTICA
        if (subareaNorm.contains("aritmetica")) {
            if ((temaNorm.contains("operacion") && temaNorm.contains("combinad")) || temaNorm.contains("combinadas")) {
                construirAritmeticaOperacionesCombinadas(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("multiplo") || temaNorm.contains("divisor")) {
                construirAritmeticaMultiplosDivisores(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("aproximacion") || temaNorm.contains("redondeo") || temaNorm.contains("naturales")) {
                construirAritmeticaAproximaciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("multiplicacion") || temaNorm.contains("division") || temaNorm.contains("entero")) {
                construirAritmeticaOperacionesEnteros(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("fraccion")) {
                construirAritmeticaFracciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("decimal")) {
                construirAritmeticaDecimales(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("divisibilidad") || temaNorm.contains("primo")) {
                construirAritmeticaDivisibilidad(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("mcd") || temaNorm.contains("mcm")) {
                construirAritmeticaMcdMcm(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("proporcion") || temaNorm.contains("regla de tres") || temaNorm.contains("razon")) {
                construirAritmeticaProporciones(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("porcentaje")) {
                construirAritmeticaPorcentajes(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("conjunto")) {
                construirAritmeticaConjuntos(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            construirAritmeticaGenerica(dto, tema, grado, parteActual, totalPartes);
            return dto;
        }

        // 6. CIENCIA Y TECNOLOGÍA / AMBIENTE
        if (subareaNorm.contains("ciencia") || subareaNorm.contains("ambiente") || subareaNorm.contains("biologia")) {
            if (temaNorm.contains("enfermedad") || temaNorm.contains("salud") || temaNorm.contains("prevencion")) {
                construirCienciaEnfermedadesSalud(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("ambiental") || temaNorm.contains("conservacion") || temaNorm.contains("contaminacion") || temaNorm.contains("calentamiento")) {
                construirCienciaProblemasAmbientales(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("digestivo") || temaNorm.contains("digestion")) {
                construirCienciaSistemaDigestivo(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("cadena") || temaNorm.contains("red") || temaNorm.contains("alimentic") || temaNorm.contains("trofic")) {
                construirCienciaCadenasAlimenticias(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("circulatorio") || temaNorm.contains("corazon") || temaNorm.contains("sangre")) {
                construirCienciaCirculatorio(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("respiratorio") || temaNorm.contains("pulmon")) {
                construirCienciaRespiratorio(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("celula")) {
                construirCienciaCelula(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("ecosistema")) {
                construirCienciaEcosistemas(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            if (temaNorm.contains("materia") || temaNorm.contains("estado")) {
                construirCienciaMateria(dto, tema, grado, parteActual, totalPartes);
                return dto;
            }
            construirCienciaGenerica(dto, tema, grado, parteActual, totalPartes);
            return dto;
        }

        // MOTOR UNIVERSAL INTELIGENTE DE RESPALDO
        construirClaseUniversal(dto, tema, subarea, grado, parteActual, totalPartes);
        return dto;
    }

    // =========================================================================
    // SESIONES ESPECIALES: FERIADO Y REPASO CURRICULAR
    // =========================================================================

    private void construirFeriado(MomentosDTO dto, String tema, String subarea, String grado, int parte, int total) {
        String subareaNorm = normalizar(subarea);
        dto.setInicioDesc("<p><strong>Consolidación Curricular y Repaso Guiado:</strong> Sesión orientada a la retroalimentación diagnóstica, nivelación pedagógica y fijación de aprendizajes fundamentales en " + subarea + " (" + grado + "). Planteamiento de los conceptos y fórmulas prioritarias del periodo.</p>");

        if (subareaNorm.contains("fisica")) {
            dto.setDesarrolloDesc("<p><strong>1. Formulario Central de Física en Pizarra:</strong></p>" +
                    "<ul>" +
                    "<li>MRUV: <code>v_f = v_0 + a·t</code>  ;  <code>d = v_0·t + (1/2)·a·t²</code>  ;  <code>v_f² = v_0² + 2·a·d</code></li>" +
                    "<li>Segunda Ley de Newton: <code>F_neta = m × a</code> (Fuerza en Newtons, masa en kg, aceleración en m/s²).</li>" +
                    "<li>Trabajo Mecánico y Energía: <code>W = F × d</code> [Joule]  ;  <code>Ec = (1/2)·m·v²</code>  ;  <code>Ep = m·g·h</code></li>" +
                    "</ul>" +
                    "<p><strong>2. Problema Integrador 1 (MRUV en Pizarra - Paso a Paso):</strong></p>" +
                    "<p><em>Enunciado:</em> Un automóvil parte con una rapidez inicial de v₀ = 12 m/s y acelera uniformemente a razón de a = 2.5 m/s² durante un tiempo de t = 8 segundos. Calcular la rapidez final alcanzada y la distancia total recorrida.<br>" +
                    "<em>Solución paso a paso:</em><br>" +
                    "• Rapidez final: v_f = 12 + (2.5)(8) = 12 + 20 = <strong>32 m/s</strong>.<br>" +
                    "• Distancia: d = (12)(8) + (0.5)(2.5)(8²) = 96 + (1.25)(64) = 96 + 80 = <strong>176 metros</strong>.</p>" +
                    "<p><strong>3. Problema Integrador 2 (Dinámica y Trabajo en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Un bloque de masa m = 6 kg en reposo sobre un piso horizontal sin fricción es empujado con una fuerza constante de F = 30 N durante una distancia de d = 15 m. Calcular la aceleración adquirida y el trabajo mecánico realizado.<br>" +
                    "• Aceleración: a = F / m = 30 N / 6 kg = <strong>5 m/s²</strong>.<br>" +
                    "• Trabajo: W = F × d = 30 N × 15 m = <strong>450 Joules</strong>.</p>" +
                    "<p><strong>4. Ejercicios de Autoevaluación para los Estudiantes:</strong><br>" +
                    "1) Un móvil frena de 25 m/s a 5 m/s en 4 s. Hallar su desaceleración. (Rpta: a = -5 m/s²).<br>" +
                    "2) Calcular la energía potencial de un objeto de 10 kg a 8 m de altura (g = 9.8 m/s²). (Rpta: Ep = 784 J).<br>" +
                    "<em>(Nota: Si la institución avanza clase regular, puede modificar este tema en cualquier momento desde el módulo de Temarios).</em></p>");
        } else if (subareaNorm.contains("quimica")) {
            dto.setDesarrolloDesc("<p><strong>1. Formulario Central de Química en Pizarra:</strong></p>" +
                    "<ul>" +
                    "<li>Estructura Atómica: <code>A = Z + n°</code>  ;  <code>#p⁺ = #e⁻ = Z</code> (átomo neutro).</li>" +
                    "<li>Gases Ideales: <code>P × V = n × R × T</code> (R = 0.082 atm·L/mol·K).</li>" +
                    "<li>Soluciones: Molaridad <code>M = n / V(L) = m / (M_molar × V)</code>.</li>" +
                    "</ul>" +
                    "<p><strong>2. Problema Integrador 1 (Resuelto en Pizarra paso a paso):</strong> Se disuelven 40 g de NaOH (Masa molar = 40 g/mol) en agua hasta obtener 2 Litros de disolución. Calcular la Molaridad.<br>" +
                    "• Moles: n = 40 g / 40 g/mol = 1 mol.<br>" +
                    "• Molaridad: M = 1 mol / 2 L = <strong>0.5 Molar (0.5 M)</strong>.</p>" +
                    "<p><strong>3. Problema Integrador 2 (Balance de Materia):</strong> Balancear: <code>C₃H₈ + 5O₂ → 3CO₂ + 4H₂O</code>. Suma de coeficientes = 1 + 5 + 3 + 4 = <strong>13</strong>.</p>" +
                    "<p><strong>4. Ejercicios para el Estudiante:</strong> 1) Moles en 88 g de CO₂ (M = 44 g/mol). (Rpta: 2 moles). 2) Balancear N₂ + 3H₂ → 2NH₃. (Rpta: Suma = 6).<br>" +
                    "<em>(Nota: Puede personalizar este tema desde el panel de Temarios).</em></p>");
        } else {
            dto.setDesarrolloDesc("<p><strong>1. Formulario y Síntesis de Conceptos Clave en Pizarra:</strong></p>" +
                    "<p>Resumen sistemático de las definiciones teóricas, propiedades operativas y algoritmos matemáticos estudiados en " + subarea + " (" + grado + ").</p>" +
                    "<p><strong>2. Problema Integrador 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                    "<p><em>Enunciado:</em> Resolver y calcular el valor numérico de la expresión: <code>E = 3 × (15 - 7) + 48 ÷ 6 - 2³</code>.<br>" +
                    "• Paréntesis: (15 - 7) = 8. Potencia: 2³ = 8.<br>" +
                    "• Operaciones: 3 × 8 = 24 y 48 ÷ 6 = 8.<br>" +
                    "• Resultado final: E = 24 + 8 - 8 = <strong>24</strong>.</p>" +
                    "<p><strong>3. Problema Integrador 2 (Ecuación y Despeje en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Resolver la ecuación lineal: <code>5(x - 2) + 14 = 3(x + 4)</code>.<br>" +
                    "• 5x - 10 + 14 = 3x + 12  ⇒  5x + 4 = 3x + 12  ⇒  2x = 8  ⇒  <strong>x = 4</strong>.</p>" +
                    "<p><strong>4. Ejercicios de Autoevaluación:</strong> 1) Resolver 4x + 7 = 31 (Rpta: x = 6). 2) Calcular 50 - [20 + 2×(10 - 4)] (Rpta: 18).<br>" +
                    "<em>(Nota: Si la institución avanza temario regular, puede editar el tema directamente en el módulo de Temarios).</em></p>");
        }
        dto.setCierreDesc("<p><strong>Cierre y Metacognición:</strong> Verificación de dudas, consolidación de fórmulas registradas en el cuaderno y balance del avance curricular.</p>");
    }

    // =========================================================================
    // IMPLEMENTACIONES DETALLADAS: FÍSICA
    // =========================================================================

    private void construirFisicaChoques(MomentosDTO dto, String tema, String grado, int parte, int total) {
        if (total == 3 && parte == 1) {
            dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Dos esferas de billar (m₁ = 0.3 kg, v₁ = 6 m/s y m₂ = 0.3 kg en reposo) colisionan frontalmente. Tras el impacto, la primera bola queda detenida. ¿Con qué rapidez se moverá la segunda bola y por qué se transfiere el movimiento?</p>");
            dto.setDesarrolloDesc("<p><strong>1. Cantidad de Movimiento Lineal (P):</strong> Magnitud física vectorial que mide el estado de movimiento dinámico de una masa: <code>P = m × v</code>. Unidad SI: [kg·m/s].</p>" +
                    "<p><strong>2. Ley de Conservación de la Cantidad de Movimiento:</strong> En todo sistema aislado donde la resultante de fuerzas externas es nula (∑F_ext = 0), se cumple:</p>" +
                    "<p><code>P_inicial = P_final  ⇒  m₁·v₁ + m₂·v₂ = m₁·v₁' + m₂·v₂'</code></p>" +
                    "<p><strong>3. Clasificación de Choques Unidimensionales:</strong></p>" +
                    "<ul>" +
                    "<li><strong>Elástico:</strong> Se conserva la cantidad de movimiento y la energía cinética (Ec). Coeficiente e = 1.</li>" +
                    "<li><strong>Inelástico:</strong> Se conserva P, pero parte de Ec se disipa en calor/deformación. 0 &lt; e &lt; 1.</li>" +
                    "<li><strong>Totalmente Inelástico (Plástico):</strong> Los cuerpos quedan unidos tras colisionar con velocidad común V. e = 0.</li>" +
                    "</ul>" +
                    "<p><strong>4. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Un auto de masa m₁ = 1200 kg a v₁ = 15 m/s impacta por detrás a un camión de m₂ = 2800 kg a v₂ = 5 m/s en su mismo sentido. Si quedan acoplados, ¿cuál es su velocidad común V?</p>" +
                    "<p><em>Solución paso a paso:</em><br>" +
                    "• P_i = m₁·v₁ + m₂·v₂ = (1200)(15) + (2800)(5) = 18 000 + 14 000 = 32 000 kg·m/s.<br>" +
                    "• P_f = (m₁ + m₂)·V = (1200 + 2800)·V = 4000·V.<br>" +
                    "• 4000·V = 32 000  ⇒  <strong>V = 8 m/s</strong> hacia adelante.</p>" +
                    "<p><strong>5. Ejercicios para el Alumno:</strong> 1) Bola de 2 kg a 10 m/s choca elásticamente contra bola de 2 kg en reposo. Hallar v₂' (Rpta: 10 m/s). 2) Disparo de bala de 20 g a 400 m/s que se incrusta en bloque de 1.98 kg en reposo. Hallar V_conjunto (Rpta: 4 m/s).</p>");
            dto.setCierreDesc("<p><strong>Síntesis Teórica:</strong> En todo choque aislado siempre se conserva la cantidad de movimiento; la conservación de la energía cinética solo ocurre si el choque es perfectamente elástico (e = 1).</p>");
        } else if (total == 3 && parte == 2) {
            dto.setInicioDesc("<p><strong>Problema de Análisis:</strong> Se deja caer una pelota de goma desde 16 metros sobre un piso rígido y rebota alcanzando 9 metros. ¿Cuál es el coeficiente de restitución del impacto y cuánta energía cinética se perdió en el rebote?</p>");
            dto.setDesarrolloDesc("<p><strong>1. Coeficiente de Restitución (e):</strong> Razón entre la velocidad relativa de separación y la velocidad relativa de aproximación:</p>" +
                    "<p><code>e = -(v₂' - v₁') / (v₂ - v₁) = |v_separación| / |v_acercamiento|</code></p>" +
                    "<p>• En rebotes verticales sucesivos sobre piso fijo: <code>e = √(h_rebote / h_caída)</code>. Altura tras n rebotes: <code>h_n = e^(2n) × h₀</code>.</p>" +
                    "<p><strong>2. Pérdida de Energía Cinética (ΔEc):</strong> <code>ΔEc = Ec_inicial - Ec_final = (1/2)·[(m₁·m₂)/(m₁ + m₂)]·(v₁ - v₂)²·(1 - e²)</code>.</p>" +
                    "<p><strong>3. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Una masa m₁ = 3 kg a v₁ = 8 m/s colisiona frontalmente contra m₂ = 1 kg a v₂ = -4 m/s (sentidos contrarios). Si el choque tiene e = 0.5, hallar las velocidades finales de ambos cuerpos.</p>" +
                    "<p><em>Solución paso a paso:</em><br>" +
                    "• Ec. Conservación P: 3(8) + 1(-4) = 3·v₁' + 1·v₂'  ⇒  20 = 3·v₁' + v₂'. (Ecuación 1)<br>" +
                    "• Ec. Restitución: e = -(v₁' - v₂') / (v₁ - v₂)  ⇒  0.5 = (v₂' - v₁') / (8 - (-4))  ⇒  v₂' - v₁' = 0.5(12) = 6  ⇒  v₂' = v₁' + 6. (Ecuación 2)<br>" +
                    "• Sustituyendo en Ec 1: 3·v₁' + (v₁' + 6) = 20  ⇒  4·v₁' = 14  ⇒  <strong>v₁' = 3.5 m/s</strong>.<br>" +
                    "• Luego: v₂' = 3.5 + 6  ⇒  <strong>v₂' = 9.5 m/s</strong>.</p>" +
                    "<p><strong>4. Problema Modelo 2 (Pizarra):</strong> Pelota lanzada desde h₀ = 25 m con e = 0.6. Altura del 1er rebote: h₁ = (0.6)²(25) = 0.36(25) = <strong>9 m</strong>. Altura del 2do rebote: h₂ = (0.6)²(9) = <strong>3.24 m</strong>.</p>");
            dto.setCierreDesc("<p><strong>Conclusiones en Pizarra:</strong> El coeficiente de restitución e cuantifica la elasticidad del material; la energía no conservada se transforma en ondas acústicas y energía térmica por deformación molecular.</p>");
        } else {
            // Parte 3 de 3 (Nivel III o Examen de Admisión)
            dto.setInicioDesc("<p><strong>Reto de Examen de Admisión UNI/UNMSM:</strong> Una bala de fusil atraviesa un bloque suspendido perdiendo la mitad de su rapidez, transfiriendo movimiento al bloque que asciende una altura h. ¿Cómo plantear sistemas con múltiples leyes de conservación simultáneas?</p>");
            dto.setDesarrolloDesc("<p><strong>1. Batería de Problemas Avanzados (Pizarra - Nivel Superior):</strong></p>" +
                    "<p><strong>Problema 1 (Péndulo Balístico):</strong></p>" +
                    "<p><em>Enunciado:</em> Un proyectil de masa m = 40 g a velocidad v₀ choca horizontalmente y queda incrustado en un bloque de madera suspendido de masa M = 3.96 kg. El conjunto oscila elevándose a una altura vertical h = 45 cm (g = 10 m/s²). Determinar la rapidez inicial v₀ del proyectil.</p>" +
                    "<p><em>Desarrollo en pizarra:</em><br>" +
                    "• Choque plástico: m·v₀ = (m + M)·V  ⇒  (0.04)·v₀ = (4.00)·V  ⇒  V = v₀ / 100.<br>" +
                    "• Conservación de energía mecánica posterior: (1/2)(m + M)V² = (m + M)g·h  ⇒  V = √(2·g·h) = √(2 × 10 × 0.45) = √9 = 3 m/s.<br>" +
                    "• Reemplazando: v₀ / 100 = 3  ⇒  <strong>v₀ = 300 m/s</strong>.</p>" +
                    "<p><strong>Problema 2 (Choque Oblicuo en 2 Dimensiones):</strong></p>" +
                    "<p><em>Enunciado:</em> Partícula A de masa m a v₀ = 12 m/s colisiona elásticamente con partícula B idéntica (masa m) en reposo. Si A se desvía 30° respecto a la horizontal, calcular la rapidez final de A y B.</p>" +
                    "<p><em>Solución:</em> Al ser masas idénticas y choque elástico, el ángulo entre ambas trayectorias finales es 90° (θ_B = 60°).<br>" +
                    "• v_A' = v₀·cos(30°) = 12·(√3/2) = <strong>6√3 m/s ≈ 10.39 m/s</strong>.<br>" +
                    "• v_B' = v₀·sen(30°) = 12·(1/2) = <strong>6 m/s</strong>.</p>" +
                    "<p><strong>3. Reto Propuesto UNI:</strong> Dos masas unidas por un resorte comprimido se liberan sobre una superficie sin fricción. Demostrar la relación de velocidades en función de las masas.</p>");
            dto.setCierreDesc("<p><strong>Estrategia de Examen:</strong> Para choques elásticos entre partículas de igual masa donde una está en reposo, los vectores velocidad finales siempre son ortogonales (forman 90° entre sí).</p>");
        }
    }

    private void construirFisicaCinematica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Un automóvil que viaja a 72 km/h frena bruscamente con una desaceleración constante de 4 m/s² al ver un obstáculo a 45 metros. ¿Logrará detenerse antes de chocar o impactará contra el obstáculo?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Conversión de Unidades SI:</strong> <code>v = 72 km/h × (5/18) = 20 m/s</code>.</p>" +
                "<p><strong>2. Fórmulas Fundamentales del MRUV en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><code>v_f = v₀ ± a·t</code> (Velocidad final)</li>" +
                "<li><code>d = v₀·t ± (1/2)·a·t²</code> (Distancia con aceleración)</li>" +
                "<li><code>v_f² = v₀² ± 2·a·d</code> (Ecuación independiente del tiempo)</li>" +
                "<li><code>d = [(v₀ + v_f) / 2] × t</code> (Distancia media)</li>" +
                "</ul>" +
                "<p><em>Signos:</em> (+) movimiento acelerado; (-) movimiento retardado/desacelerado.</p>" +
                "<p><strong>3. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Resolución del caso inicial:</em> Datos: v₀ = 20 m/s, v_f = 0 (se detiene), a = 4 m/s².<br>" +
                "• Usamos: v_f² = v₀² - 2·a·d  ⇒  0 = 20² - 2(4)·d  ⇒  8·d = 400  ⇒  <strong>d = 50 metros</strong>.<br>" +
                "• <em>Conclusión física:</em> Como el obstáculo está a 45 m y el auto requiere 50 m para frenar, <strong>sí impacta contra el obstáculo a los 45 m</strong>.</p>" +
                "<p><strong>4. Problema Modelo 2 (Pizarra):</strong> Móvil parte del reposo (v₀ = 0) con a = 3 m/s². Calcular su velocidad y distancia a los 6 segundos.<br>" +
                "• v_f = 0 + (3)(6) = <strong>18 m/s</strong>.<br>" +
                "• d = (1/2)(3)(6²) = (1.5)(36) = <strong>54 metros</strong>.</p>" +
                "<p><strong>5. Ejercicios Propuestos:</strong> 1) Móvil con v₀ = 5 m/s acelera a 2 m/s² durante 4 s. Hallar d (Rpta: 36 m). 2) Tren frena de 30 m/s a 10 m/s en 100 m. Hallar aceleración (Rpta: -4 m/s²).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En el MRUV la aceleración permanece constante e indica la tasa de cambio de la velocidad en cada unidad de tiempo; la elección de la fórmula adecuada depende de identificar la variable que no interviene en los datos.</p>");
    }

    private void construirFisicaDinamica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Una persona empuja con una fuerza horizontal de 100 N una caja de 20 kg apoyada en un piso rugoso cuyo coeficiente de fricción cinético es μ_k = 0.3. ¿Se acelerará la caja y con qué valor?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Segunda Ley de Newton:</strong> La aceleración de un cuerpo es directamente proporcional a la fuerza resultante e inversamente proporcional a su masa inercial:</p>" +
                "<p><code>∑F = m × a  ⇒  F_resultante = m × a</code> [N = kg·m/s²]</p>" +
                "<p><strong>2. Fuerza de Rozamiento Cinético (f_k):</strong> <code>f_k = μ_k × N</code> (donde N es la fuerza normal del plano de apoyo).</p>" +
                "<p><strong>3. Diagrama de Cuerpo Libre (DCL) en Pizarra:</strong> Eje vertical en equilibrio: ∑F_y = 0  ⇒  N = P = m·g = (20)(9.8) = 196 N.</p>" +
                "<p><strong>4. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p>• Fuerza de rozamiento: f_k = 0.3 × 196 = 58.8 N.<br>" +
                "• Fuerza resultante horizontal: F_res = F - f_k = 100 - 58.8 = 41.2 N.<br>" +
                "• Aceleración del bloque: a = F_res / m = 41.2 / 20 = <strong>2.06 m/s²</strong> hacia adelante.</p>" +
                "<p><strong>5. Problema Modelo 2 (Plano Inclinado con Ángulo θ = 37°):</strong> Masa m = 10 kg, sen(37°) = 0.6, cos(37°) = 0.8, sin fricción.<br>" +
                "• Fuerza paralela al plano: F_x = m·g·sen(37°) = (10)(10)(0.6) = 60 N.<br>" +
                "• Aceleración de caída: a = F_x / m = 60 / 10 = <strong>6 m/s²</strong>.</p>" +
                "<p><strong>6. Ejercicios Propuestos:</strong> Bloque de 5 kg jalado por F = 40 N con f_k = 10 N. Hallar aceleración (Rpta: 6 m/s²).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para aplicar la segunda ley de Newton es obligatorio trazar el DCL y descomponer vectorialmente todas las fuerzas en los ejes perpendicular y paralelo al movimiento.</p>");
    }

    private void construirFisicaEstatica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> Un semáforo de 120 N cuelga en el centro de dos cables que forman ángulos simétricos de 37° con el techo horizontal. ¿Qué tensión soporta cada cable para que el semáforo no caiga?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Primera Condición de Equilibrio (Translacional):</strong> Para que un cuerpo puntual o rígido no acelere linealmente, la resultante de todas las fuerzas externas debe ser nula:</p>" +
                "<p><code>∑F = 0  ⇒  ∑F_x = 0  y  ∑F_y = 0</code></p>" +
                "<p><strong>2. Segunda Condición de Equilibrio (Rotacional):</strong> La suma algebraica de los momentos de fuerza (torque) respecto a cualquier centro de giro (O) es cero: <code>∑M_O = 0</code>. Donde <code>M_O = ± F × d_perpendicular</code>.</p>" +
                "<p><strong>3. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p>• DCL del semáforo: Tensión T en cada cable, peso P = 120 N hacia abajo.<br>" +
                "• Eje vertical: 2·T·sen(37°) = P  ⇒  2·T·(0.6) = 120  ⇒  1.2·T = 120  ⇒  <strong>T = 100 N</strong> en cada cable.</p>" +
                "<p><strong>4. Problema Modelo 2 (Barra Homogénea en Equilibrio):</strong> Barra de longitud L = 4 m y peso P = 80 N apoyada en su extremo izquierdo (O). A 3 m se cuelga un peso de 100 N. ¿Qué fuerza vertical ascendente F en el extremo derecho (4 m) equilibra la barra?<br>" +
                "• Centro de gravedad de la barra homogénea en L/2 = 2 m.<br>" +
                "• ∑M_O = 0  ⇒  F×(4) - (80)×(2) - (100)×(3) = 0  ⇒  4F = 160 + 300 = 460  ⇒  <strong>F = 115 N</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Un cuerpo se encuentra en equilibrio estático completo únicamente cuando satisface simultáneamente ∑F = 0 (no se traslada) y ∑M = 0 (no gira).</p>");
    }

    private void construirFisicaTrabajoEnergia(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Una montaña rusa desciende desde una colina de 45 metros de altura partiendo del reposo. Despreciando el rozamiento con los rieles, ¿con qué rapidez llegará al punto más bajo a nivel del suelo?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Trabajo Mecánico (W):</strong> Magnitud escalar: <code>W = F × d × cos(θ)</code> [Joule = N·m].</p>" +
                "<p><strong>2. Tipos de Energía Mecánica:</strong></p>" +
                "<ul>" +
                "<li><strong>Energía Cinética:</strong> <code>Ec = (1/2) × m × v²</code></li>" +
                "<li><strong>Energía Potencial Gravitatoria:</strong> <code>Ep = m × g × h</code></li>" +
                "<li><strong>Energía Potencial Elástica:</strong> <code>Ee = (1/2) × k × x²</code></li>" +
                "</ul>" +
                "<p><strong>3. Principio de Conservación de la Energía Mecánica:</strong> En ausencia de fuerzas disipativas (rozamiento, resistencia del aire):</p>" +
                "<p><code>Em_inicial = Em_final  ⇒  Ec₁ + Ep₁ = Ec₂ + Ep₂</code></p>" +
                "<p><strong>4. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p>• En la cima (punto 1): v₁ = 0 ⇒ Ec₁ = 0; Ep₁ = m·g·h₁ = m(9.8)(45).<br>" +
                "• En la base (punto 2): h₂ = 0 ⇒ Ep₂ = 0; Ec₂ = (1/2)·m·v₂².<br>" +
                "• Por conservación: m·g·h₁ = (1/2)·m·v₂²  ⇒  v₂ = √(2·g·h₁) = √(2 × 9.8 × 45) = √882 ≈ <strong>29.7 m/s ≈ 107 km/h</strong>.</p>" +
                "<p><strong>5. Ejercicios Propuestos:</strong> Bloque de 4 kg cae desde 20 m (g = 10 m/s²). Hallar Ec al tocar el piso (Rpta: 800 J).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La energía mecánica no se crea ni se destruye, solo se transforma entre energía potencial y cinética cuando actúan exclusivamente fuerzas conservativas.</p>");
    }

    private void construirFisicaHidrostatica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> ¿Por qué un enorme barco de acero de miles de toneladas flota sobre el océano, mientras que una pequeña moneda de acero de pocos gramos se hunde rápidamente hasta el fondo?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Presión Hidrostática (P_h):</strong> Presión ejercida por una columna de líquido en reposo a profundidad h:</p>" +
                "<p><code>P_h = ρ_líquido × g × h</code> [Pascal = N/m²]. Densidad del agua dulce: ρ_agua = 1000 kg/m³.</p>" +
                "<p><strong>2. Principio de Pascal:</strong> La presión aplicada a un fluido encerrado se transmite con igual intensidad en todas las direcciones: <code>F₁ / A₁ = F₂ / A₂</code> (Prensa hidráulica).</p>" +
                "<p><strong>3. Principio de Arquímedes (Empuje Hidrostático E):</strong> Todo cuerpo sumergido experimenta una fuerza vertical ascendente igual al peso del volumen de fluido desalojado:</p>" +
                "<p><code>E = ρ_líquido × g × V_sumergido</code></p>" +
                "<p><strong>4. Problema Modelo 1 (Resuelto en Pizarra):</strong> Un submarino navega a una profundidad de h = 50 m en agua de mar (ρ = 1030 kg/m³, g = 9.8 m/s²). Calcular la presión hidrostática que soportan sus escotillas.<br>" +
                "• P_h = (1030 kg/m³) × (9.8 m/s²) × (50 m) = <strong>504 700 Pa = 504.7 kPa ≈ 5 atmósferas</strong>.</p>" +
                "<p><strong>5. Problema Modelo 2 (Prensa Hidráulica):</strong> Émbolo menor A₁ = 10 cm² con fuerza F₁ = 50 N. Émbolo mayor A₂ = 400 cm². Carga levantada F₂:<br>" +
                "• F₂ = F₁ × (A₂ / A₁) = 50 × (400 / 10) = 50 × 40 = <strong>2000 N</strong> (Multiplica la fuerza por 40).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La flotación de un cuerpo depende de la relación entre el empuje hidrostático y el peso total del objeto (determinada por la densidad media).</p>");
    }

    private void construirFisicaElectricidad(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> En una instalación domiciliaria se conecta un horno microondas de 1200 W a una toma de corriente de 220 V. ¿Qué intensidad de corriente eléctrica circula por el cable y qué resistencia ofrece el aparato?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Ley de Coulomb:</strong> Fuerza electrostática entre cargas puntuales: <code>F = k × (|q₁|·|q₂|) / d²</code> (k = 9 × 10⁹ N·m²/C²).</p>" +
                "<p><strong>2. Ley de Ohm:</strong> La diferencia de potencial eléctrico (V) es directamente proporcional a la intensidad de corriente (I):</p>" +
                "<p><code>V = I × R</code> [Volt = Amperio × Ohmio]</p>" +
                "<p><strong>3. Potencia Eléctrica (P):</strong> <code>P = V × I = I² × R = V² / R</code> [Watt].</p>" +
                "<p><strong>4. Asociación de Resistencias:</strong></p>" +
                "<ul>" +
                "<li><strong>En Serie:</strong> <code>R_eq = R₁ + R₂ + R₃</code> (misma corriente I).</li>" +
                "<li><strong>En Paralelo:</strong> <code>1 / R_eq = 1/R₁ + 1/R₂</code> ⇒ <code>R_eq = (R₁·R₂) / (R₁ + R₂)</code> (mismo voltaje V).</li>" +
                "</ul>" +
                "<p><strong>5. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p>• Corriente del microondas: I = P / V = 1200 W / 220 V = <strong>5.45 A</strong>.<br>" +
                "• Resistencia interna: R = V / I = 220 V / 5.45 A = <strong>40.37 Ω</strong>.</p>" +
                "<p><strong>6. Problema Modelo 2 (Circuito Mixto):</strong> Resistencias de R₁ = 6 Ω y R₂ = 3 Ω en paralelo conectadas a una fuente de 12 V.<br>" +
                "• R_eq = (6 × 3) / (6 + 3) = 18 / 9 = 2 Ω.<br>" +
                "• Corriente total del circuito: I_total = 12 V / 2 Ω = <strong>6 Amperios</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En circuitos paralelos el voltaje es idéntico en cada rama y la resistencia equivalente siempre es menor que la menor de las resistencias individuales.</p>");
    }

    private void construirFisicaVectores(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Problema Gráfico en Pizarra:</strong> Dos barcos remolcadores tiran de una barcaza con fuerzas de 30 kN y 40 kN formando un ángulo recto (90°) entre sus cables. ¿Cuál es la fuerza neta resultante que impulsa la barcaza?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Magnitud Vectorial:</strong> Posee módulo, dirección y sentido. Notación: $\\vec{A} = (A_x, A_y)$.</p>" +
                "<p><strong>2. Descomposición Rectangular en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><code>A_x = |A| × cos(θ)</code> (Componente horizontal)</li>" +
                "<li><code>A_y = |A| × sen(θ)</code> (Componente vertical)</li>" +
                "<li>Módulo: <code>|A| = √(A_x² + A_y²)</code>. Dirección: <code>tan(θ) = A_y / A_x</code>.</li>" +
                "</ul>" +
                "<p><strong>3. Método del Paralelogramo (Ángulo α cualquiera):</strong> <code>R = √(A² + B² + 2·A·B·cos(α))</code>.</p>" +
                "<p><strong>4. Problema Modelo 1 (Resuelto en Pizarra):</strong> Caso perpendicular (α = 90°, cos(90°) = 0):<br>" +
                "• R = √(30² + 40²) = √(900 + 1600) = √2500 = <strong>50 kN</strong>.<br>" +
                "• Ángulo con el remolcador de 30 kN: tan(θ) = 40 / 30 = 4/3  ⇒  <strong>θ = 53°</strong>.</p>" +
                "<p><strong>5. Problema Modelo 2 (Descomposición Vectorial):</strong> Vector F = 100 N a 37° sobre la horizontal.<br>" +
                "• F_x = 100 × cos(37°) = 100 × 0.8 = <strong>80 N</strong>.<br>" +
                "• F_y = 100 × sen(37°) = 100 × 0.6 = <strong>60 N</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para operar sistemas de múltiples vectores la técnica estándar más eficiente es descomponer cada vector en sus componentes cartesianas x e y y sumar algebraicamente.</p>");
    }

    private void construirFisicaTermodinamica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Se suministran 4 200 Joules de calor a un recipiente con 200 gramos de agua a 20 °C (Ce = 1 cal/g·°C = 4186 J/kg·°C). ¿Cuál será su temperatura final alcanzada y qué diferencia existe entre calor y temperatura?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Calorimetría y Transferencia de Calor:</strong></p>" +
                "<ul>" +
                "<li><strong>Calor Sensible (Q):</strong> <code>Q = m × Ce × ΔT</code> (donde ΔT = T_final - T_inicial).</li>" +
                "<li><strong>Equilibrio Térmico:</strong> En un calorímetro ideal: <code>∑Q = 0  ⇒  Q_ganado + Q_perdido = 0</code>.</li>" +
                "<li><strong>Calor Latente de Cambio de Fase (Q_L):</strong> <code>Q = m × L</code> (Fusión del hielo: L_f = 80 cal/g; Vaporización: L_v = 540 cal/g).</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> ¿Cuánto calor en calorías se requiere para calentar 500 g de agua desde 15 °C hasta 85 °C? (Ce_agua = 1 cal/g·°C).<br>" +
                "• ΔT = 85 °C - 15 °C = 70 °C.<br>" +
                "• Q = (500 g) × (1 cal/g·°C) × (70 °C) = <strong>35 000 calorías = 35 kcal</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Equilibrio Térmico en Pizarra):</strong></p>" +
                "<p>Se mezclan 200 g de agua a 80 °C con 300 g de agua a 20 °C. Hallar la temperatura final de equilibrio Te:<br>" +
                "• Q_ganado = Q_perdido  ⇒  300 × 1 × (Te - 20) = 200 × 1 × (80 - Te)<br>" +
                "• 3(Te - 20) = 2(80 - Te)  ⇒  3Te - 60 = 160 - 2Te  ⇒  5Te = 220  ⇒  <strong>Te = 44 °C</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos:</strong> 1) Calor para fundir 50 g de hielo a 0 °C (Rpta: Q = 50 × 80 = 4 000 cal). 2) Mezcla de 100 g de agua a 10 °C con 100 g de agua a 90 °C (Rpta: Te = 50 °C).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El calor es energía en tránsito que fluye espontáneamente desde el cuerpo más caliente hacia el más frío hasta alcanzar el equilibrio térmico.</p>");
    }

    private void construirFisicaOndasOptica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Una emisora transmite ondas de radio con una frecuencia de f = 100 MHz. Si viajan a la velocidad de la luz (c = 3×10⁸ m/s), ¿cuál es la longitud de onda de la señal y qué distancia separa dos crestas sucesivas?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Fenómenos Ondulatorios y Óptica en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Ecuación Fundamental de las Ondas:</strong> <code>v = λ × f</code> (v: velocidad en m/s, λ: longitud de onda en m, f: frecuencia en Hz). Periodo: <code>T = 1 / f</code>.</li>" +
                "<li><strong>Ley de Snell (Refracción):</strong> <code>n₁ × sen(θ₁) = n₂ × sen(θ₂)</code>. Índice de refracción: <code>n = c / v</code>.</li>" +
                "<li><strong>Velocidad del Sonido en el aire:</strong> v_sonido ≈ 340 m/s a 20 °C.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Ondas - Resuelto en Pizarra):</strong></p>" +
                "<p>• Frecuencia: f = 100 MHz = 100 × 10⁶ Hz = 10⁸ Hz. Velocidad: c = 3 × 10⁸ m/s.<br>" +
                "• Longitud de onda: λ = v / f = (3 × 10⁸ m/s) / (10⁸ Hz) = <strong>3 metros</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Eco y Sonido en Pizarra):</strong></p>" +
                "<p>Un montañista grita frente a un nevado y escucha su eco tras t = 1.6 s. ¿A qué distancia se encuentra la pared? (v = 340 m/s).<br>" +
                "• Ida y vuelta: 2d = v × t = 340 m/s × 1.6 s = 544 m  ⇒  d = 544 / 2 = <strong>272 metros</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos:</strong> 1) Onda con f = 170 Hz en aire (v = 340 m/s). Hallar λ (Rpta: 2 m). 2) Onda con periodo T = 0.02 s. Hallar frecuencia (Rpta: 50 Hz).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Las ondas transportan energía sin transporte neto de masa a través del medio o del vacío en el caso electromagnético.</p>");
    }

    private void construirFisicaGenerica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Planteamiento experimental sobre <em>" + tema + "</em> (" + grado + "): se analiza un fenómeno físico directo determinando magnitudes vectoriales y escalares, unidades en el Sistema Internacional (SI) y la relación causa-efecto a resolver.</p>");
        dto.setDesarrolloDesc("<p><strong>1. Leyes Físicas y Ecuaciones Centrales de " + tema + ":</strong></p>" +
                "<ul>" +
                "<li>Magnitudes Fundamentales y Derivadas: masa (kg), longitud (m), tiempo (s), fuerza (N), trabajo (J).</li>" +
                "<li>Dinámica Lineal: <code>F_neta = m × a</code> (Segunda Ley de Newton).</li>" +
                "<li>Cinemática Lineal: <code>d = v × t</code> (MRU)  ;  <code>a = (v_f - v_0) / t</code> (Aceleración constante).</li>" +
                "<li>Trabajo y Potencia Mecánica: <code>W = F × d</code> [Joules]  ;  <code>P = W / t</code> [Watts].</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> Un cuerpo de masa m = 12 kg en reposo (v₀ = 0) es impulsado por una fuerza constante de F = 48 N durante t = 5 segundos sobre superficie sin rozamiento. Calcular la aceleración y la distancia recorrida.<br>" +
                "<em>Solución paso a paso:</em><br>" +
                "• Por 2da Ley de Newton: a = F / m = 48 N / 12 kg = <strong>4 m/s²</strong>.<br>" +
                "• Distancia recorrida: d = v₀·t + (1/2)·a·t² = 0 + (1/2)(4)(5²) = 2 × 25 = <strong>50 metros</strong>.<br>" +
                "• Rapidez final: v_f = a·t = 4 × 5 = 20 m/s.</p>" +
                "<p><strong>3. Problema Modelo 2 (Trabajo y Energía en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Para el cuerpo anterior, calcular el trabajo realizado por la fuerza de 48 N a lo largo de los 50 m y verificar su correspondencia con la energía cinética final.<br>" +
                "• Trabajo: W = F × d = 48 N × 50 m = <strong>2 400 Joules</strong>.<br>" +
                "• Energía cinética: Ec = (1/2)·m·v_f² = (1/2)(12)(20²) = 6 × 400 = <strong>2 400 Joules</strong>. (¡Teorema Trabajo-Energía verificado!).</p>" +
                "<p><strong>4. Ejercicios Propuestos para los Alumnos:</strong><br>" +
                "1) Un móvil con MRU recorre 360 km en 4 horas. Hallar su rapidez en m/s. (Rpta: 90 km/h = 25 m/s).<br>" +
                "2) Fuerza requerida para acelerar una masa de 5 kg a razón de 6 m/s². (Rpta: F = 30 N).</p>");
        dto.setCierreDesc("<p><strong>Síntesis:</strong> Toda resolución física en pizarra exige tres pasos rigurosos: esquema de fuerzas / DCL, homogeneización de unidades en el SI y aplicación de la ecuación gobernante.</p>");
    }

    // =========================================================================
    // IMPLEMENTACIONES DETALLADAS: ÁLGEBRA
    // =========================================================================

    private void construirAlgebraFunciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        String temaNorm = normalizar(tema);

        if (temaNorm.contains("iv") || temaNorm.contains("inversa") || temaNorm.contains("compuesta")) {
            // FUNCIONES IV: FUNCIÓN INVERSA Y COMPOSICIÓN DE FUNCIONES
            dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Una empresa de conversión monetaria aplica una tarifa según f(x) = (3x - 5) / (2x + 1). Si un cliente conoce el monto final recibido, ¿cómo se define y despeja la función inversa f⁻¹(x) para reconstruir el monto original, y qué condición de inyectividad debe cumplirse?</p>");
            dto.setDesarrolloDesc("<p><strong>1. Función Inversa (f⁻¹) en Pizarra:</strong></p>" +
                    "<ul>" +
                    "<li><strong>Condición de Existencia:</strong> f debe ser una función <strong>biyectiva</strong> (inyectiva y sobreyectiva).</li>" +
                    "<li><strong>Simetría Gráfica:</strong> La gráfica de f⁻¹(x) es simétrica respecto a la recta identidad <code>y = x</code>.</li>" +
                    "<li><strong>Dominio y Rango Cruzados:</strong> <code>Dom(f⁻¹) = Ran(f)</code>  y  <code>Ran(f⁻¹) = Dom(f)</code>.</li>" +
                    "<li><strong>Composición de Funciones:</strong> <code>(f ∘ g)(x) = f(g(x))</code>.</li>" +
                    "</ul>" +
                    "<p><strong>2. Problema Modelo 1 (Cálculo de Función Inversa en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Dada <code>f(x) = (3x - 5) / (2x + 1)</code>, hallar su inversa f⁻¹(x) y su dominio.<br>" +
                    "<em>Solución paso a paso:</em><br>" +
                    "1. Escribimos: y = (3x - 5) / (2x + 1).<br>" +
                    "2. Despejamos x: y(2x + 1) = 3x - 5  ⇒  2xy + y = 3x - 5.<br>" +
                    "3. Agrupamos: 2xy - 3x = -y - 5  ⇒  x(2y - 3) = -(y + 5).<br>" +
                    "4. Despejamos x: x = (y + 5) / (3 - 2y).<br>" +
                    "5. Intercambiamos variables: <strong>f⁻¹(x) = (x + 5) / (3 - 2x)</strong>.<br>" +
                    "• Dominio: 3 - 2x ≠ 0  ⇒  <strong>Dom(f⁻¹) = ℝ - {3/2}</strong>.</p>" +
                    "<p><strong>3. Problema Modelo 2 (Composición de Funciones en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Si f(x) = 2x + 7 y g(x) = 3x - 4, hallar (f ∘ g)(x) y calcular (f ∘ g)(3).<br>" +
                    "• (f ∘ g)(x) = f(g(x)) = 2(3x - 4) + 7 = 6x - 8 + 7 = <strong>6x - 1</strong>.<br>" +
                    "• Evaluando en x = 3: (f ∘ g)(3) = 6(3) - 1 = 18 - 1 = <strong>17</strong>.</p>" +
                    "<p><strong>4. Ejercicios Propuestos:</strong> 1) Inversa de f(x) = 4x - 9 (Rpta: f⁻¹(x) = (x + 9)/4). 2) Si h(x) = x² + 1 y g(x) = 2x, calcular (g ∘ h)(2) (Rpta: 10).</p>");
            dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para que exista la función inversa f⁻¹ es indispensable que la función original sea inyectiva; en tal caso f(f⁻¹(x)) = x para todo x de su dominio.</p>");
            return;
        }

        if (temaNorm.contains("ii") || temaNorm.contains("dominio") || temaNorm.contains("rango")) {
            // FUNCIONES II: DOMINIO, RANGO Y RESTRICCIONES REALES
            dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> En la expresión algebraica f(x) = √(2x - 8) / (x² - 16), ¿qué valores reales de x anulan el denominador o hacen negativo el radicando y cómo se formaliza matemáticamente el cálculo de su Dominio y Rango?</p>");
            dto.setDesarrolloDesc("<p><strong>1. Restricciones Fundamentales en el Campo Real (ℝ):</strong></p>" +
                    "<ul>" +
                    "<li><strong>Fracciones (Denominador no nulo):</strong> <code>f(x) = P(x) / Q(x)  ⇒  Q(x) ≠ 0</code>.</li>" +
                    "<li><strong>Radicales de índice par (Radicando no negativo):</strong> <code>f(x) = ²ⁿ√(P(x))  ⇒  P(x) ≥ 0</code>.</li>" +
                    "<li><strong>Polinomios:</strong> Para todo polinomio P(x), su dominio es siempre todos los números reales: <code>Dom(P) = ℝ</code>.</li>" +
                    "</ul>" +
                    "<p><strong>2. Problema Modelo 1 (Dominio de Función Racional en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Determinar el dominio de: <code>f(x) = (5x + 2) / (x² - 16)</code>.<br>" +
                    "<em>Solución paso a paso:</em><br>" +
                    "• El denominador no puede ser cero: x² - 16 ≠ 0  ⇒  (x - 4)(x + 4) ≠ 0.<br>" +
                    "• Valores excluidos: x ≠ 4  y  x ≠ -4.<br>" +
                    "• <strong>Dom(f) = ℝ - {-4, 4} = ⟨-∞, -4⟩ ∪ ⟨-4, 4⟩ ∪ ⟨4, +∞⟩</strong>.</p>" +
                    "<p><strong>3. Problema Modelo 2 (Dominio y Rango de Función Radical en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Hallar el dominio y rango de: <code>g(x) = √(2x - 8) + 3</code>.<br>" +
                    "• <em>Dominio:</em> 2x - 8 ≥ 0  ⇒  2x ≥ 8  ⇒  x ≥ 4  ⇒  <strong>Dom(g) = [4, +∞⟩</strong>.<br>" +
                    "• <em>Rango:</em> Como √(2x - 8) ≥ 0, al sumar 3 se tiene: √(2x - 8) + 3 ≥ 3  ⇒  <strong>Ran(g) = [3, +∞⟩</strong>.</p>" +
                    "<p><strong>4. Ejercicios para el Alumno:</strong> 1) Dominio de f(x) = 1/(x - 7) (Rpta: ℝ - {7}). 2) Dominio de h(x) = √(10 - 2x) (Rpta: ⟨-∞, 5]).</p>");
            dto.setCierreDesc("<p><strong>Conclusiones:</strong> El dominio se halla analizando las restricciones sobre la variable x; el rango se deduce a partir del comportamiento y acotamiento de la función.</p>");
            return;
        }

        // FUNCIONES GENERALES / I / III
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Una empresa de telefonía cobra una tarifa fija mensual de S/ 25 más S/ 0.20 por cada minuto adicional consumido. ¿Cómo se expresa algebraicamente el costo total en función de los minutos consumidos y cuál es el dominio y rango de esta relación?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Definición Formal de Función (f):</strong> Una relación f entre dos conjuntos A y B es función si a cada elemento x ∈ A (dominio) le corresponde un ÚNICO elemento y ∈ B (rango):</p>" +
                "<p><code>(x, y₁) ∈ f  y  (x, y₂) ∈ f  ⇒  y₁ = y₂</code></p>" +
                "<p><strong>2. Funciones Notables en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Función Lineal:</strong> <code>f(x) = m·x + b</code> (Pendiente m, intercepto b). Dom(f) = ℝ, Ran(f) = ℝ.</li>" +
                "<li><strong>Función Cuadrática:</strong> <code>f(x) = a·x² + b·x + c</code> (a ≠ 0). Vértice: <code>h = -b / (2a)</code>, <code>k = f(h)</code>. Si a &gt; 0: Ran = [k, +∞); si a &lt; 0: Ran = (-∞, k].</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Hallar el dominio de la función real: <code>f(x) = √(2x - 8) / (x - 7)</code>.<br>" +
                "• Restricción de raíz: 2x - 8 ≥ 0  ⇒  x ≥ 4  ⇒  x ∈ [4, +∞).<br>" +
                "• Restricción de denominador: x - 7 ≠ 0  ⇒  x ≠ 7.<br>" +
                "• Interceptando: <strong>Dom(f) = [4, +∞) - {7}</strong>.</p>" +
                "<p><strong>4. Problema Modelo 2 (Vértice y Rango de Cuadrática en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Dada <code>f(x) = x² - 6x + 5</code>, hallar su vértice y su rango.<br>" +
                "• h = -(-6) / (2·1) = 6 / 2 = 3.<br>" +
                "• k = f(3) = 3² - 6(3) + 5 = 9 - 18 + 5 = -4.<br>" +
                "• Vértice: <strong>V = (3, -4)</strong>. Como a = 1 &gt; 0: <strong>Ran(f) = [-4, +∞)</strong>.</p>" +
                "<p><strong>5. Ejercicios para el Alumno:</strong> 1) Dom(f) de f(x) = 1/(x² - 9) (Rpta: ℝ - {-3, 3}). 2) Vértice de f(x) = -x² + 4x + 1 (Rpta: (2, 5)).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para graficar y analizar una función cuadrática el punto clave es el cálculo del vértice (h, k), que determina los valores máximos o mínimos y el rango de la función.</p>");
    }

    private void construirAlgebraLogaritmos(MomentosDTO dto, String tema, String grado, int parte, int total) {
        String temaNorm = normalizar(tema);

        if (temaNorm.contains("ii") || temaNorm.contains("sistema") || temaNorm.contains("ecuacion")) {
            // LOGARITMOS II: ECUACIONES LOGARÍTMICAS Y SISTEMAS CON CVA
            dto.setInicioDesc("<p><strong>Pregunta Detonante en Pizarra:</strong> Al resolver log₂(x + 3) + log₂(x - 3) = 4 obtenemos algebraicamente x = 5 y x = -5. ¿Por qué x = -5 no es solución de la ecuación original y cómo se define el Campo de Valores Admisibles (CVA)?</p>");
            dto.setDesarrolloDesc("<p><strong>1. Propiedades Avanzadas de Logaritmos en Pizarra:</strong></p>" +
                    "<ul>" +
                    "<li><strong>Cambio de Base:</strong> <code>log_b(A) = log_c(A) / log_c(b)</code> (para c &gt; 0 y c ≠ 1).</li>" +
                    "<li><strong>Regla de la Cadena:</strong> <code>log_b(a) × log_c(b) × log_d(c) = log_d(a)</code>.</li>" +
                    "<li><strong>Exponente en Base y Argumento:</strong> <code>log_(b^n)(a^m) = (m / n) × log_b(a)</code>.</li>" +
                    "<li><strong>Condición de Existencia (CVA):</strong> Para log_b(N), obligatoriamente <code>N &gt; 0</code> , <code>b &gt; 0</code> y <code>b ≠ 1</code>.</li>" +
                    "</ul>" +
                    "<p><strong>2. Problema Modelo 1 (Ecuación con CVA en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Resolver en ℝ: <code>log₂(x + 3) + log₂(x - 3) = 4</code>.<br>" +
                    "<em>Solución paso a paso:</em><br>" +
                    "1. CVA: x + 3 &gt; 0 ⇒ x &gt; -3  y  x - 3 &gt; 0 ⇒ x &gt; 3. Intersección: <strong>x &gt; 3</strong>.<br>" +
                    "2. Propiedad de suma: log₂[(x + 3)(x - 3)] = 4  ⇒  log₂(x² - 9) = 4.<br>" +
                    "3. Aplicamos definición: x² - 9 = 2⁴ = 16  ⇒  x² = 25  ⇒  x = ±5.<br>" +
                    "4. Contrastamos con el CVA: Como x &gt; 3, se descarta x = -5.<br>" +
                    "• <strong>Conjunto Solución: C.S. = {5}</strong>.</p>" +
                    "<p><strong>3. Problema Modelo 2 (Cambio de Base en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> Resolver: <code>log₃(x) + log₉(x) = 6</code>.<br>" +
                    "• Como 9 = 3², usamos: log₉(x) = log_(3²)(x) = (1/2)·log₃(x).<br>" +
                    "• log₃(x) + (1/2)·log₃(x) = 6  ⇒  (3/2)·log₃(x) = 6.<br>" +
                    "• log₃(x) = (6 × 2) / 3 = 4.<br>" +
                    "• Aplicando definición: x = 3⁴ = <strong>81</strong>.</p>" +
                    "<p><strong>4. Ejercicios Propuestos:</strong><br>" +
                    "1) Resolver log(x + 2) - log(x - 1) = 1. (Rpta: (x+2)/(x-1) = 10 ⇒ x + 2 = 10x - 10 ⇒ 9x = 12 ⇒ x = 4/3).<br>" +
                    "2) Resolver log₅(2x - 1) = 2. (Rpta: 2x - 1 = 25 ⇒ x = 13).</p>");
            dto.setCierreDesc("<p><strong>Conclusiones:</strong> En toda ecuación logarítmica es obligatorio determinar el CVA antes de simplificar, ya que las propiedades operativas pueden introducir raíces extrañas que invalidan la solución.</p>");
            return;
        }

        // LOGARITMOS I: DEFINICIÓN Y PROPIEDADES BÁSICAS
        dto.setInicioDesc("<p><strong>Pregunta Detonante en Pizarra:</strong> ¿A qué exponente debemos elevar el número 2 para obtener exactamente 1024? ¿Y a qué exponente debemos elevar la base 3 para obtener 1/27? ¿Cómo formaliza el álgebra esta operación inversa a la potenciación?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Definición Formal de Logaritmo:</strong></p>" +
                "<p><code>log_b(N) = x  ⇔  b^x = N</code></p>" +
                "<p><em>Condiciones de Existencia (CVA):</em> Número N &gt; 0, Base b &gt; 0 y b ≠ 1.</p>" +
                "<p><strong>2. Propiedades Fundamentales en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><code>log_b(1) = 0</code> y <code>log_b(b) = 1</code>.</li>" +
                "<li><code>log_b(A × B) = log_b(A) + log_b(B)</code> (Logaritmo de un producto).</li>" +
                "<li><code>log_b(A / B) = log_b(A) - log_b(B)</code> (Logaritmo de un cociente).</li>" +
                "<li><code>log_b(A^n) = n × log_b(A)</code> (Regla del sombrero).</li>" +
                "<li><code>b^(log_b(N)) = N</code> (Identidad fundamental).</li>" +
                "<li><code>log_b(A) = log_c(A) / log_c(b)</code> (Cambio de base).</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Calcular el valor numérico de: <code>E = log₂(32) + log₃(81) - log₅(125) + log₇(1)</code>.<br>" +
                "<em>Solución:</em><br>" +
                "• log₂(32) = 5 (porque 2⁵ = 32); log₃(81) = 4 (porque 3⁴ = 81).<br>" +
                "• log₅(125) = 3 (porque 5³ = 125); log₇(1) = 0.<br>" +
                "• E = 5 + 4 - 3 + 0 = <strong>6</strong>.</p>" +
                "<p><strong>4. Problema Modelo 2 (Ecuación Logarítmica en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Resolver en ℝ: <code>log(x + 3) + log(x - 3) = log(16)</code>.<br>" +
                "• log[(x + 3)(x - 3)] = log(16)  ⇒  x² - 9 = 16  ⇒  x² = 25  ⇒  x = ±5.<br>" +
                "• Verificación CVA: x &gt; 3  ⇒  <strong>C.S. = {5}</strong>.</p>" +
                "<p><strong>5. Ejercicios Propuestos:</strong> 1) Resolver log₂(x² - 1) = 3 (Rpta: x = ±3). 2) Reducir log(50) + log(20) (Rpta: log(1000) = 3).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En toda ecuación logarítmica es imperativo verificar el Campo de Valores Admisibles (CVA) para descartar raíces extrañas que originen logaritmos de números negativos o cero.</p>");
    }

    private void construirAlgebraLeyesExponentes(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> ¿Cómo simplificar expresiones algebraicas complejas como (2^(n+4) - 2^(n+1)) / 2^(n+2) sin necesidad de conocer el valor numérico de n?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Leyes Principales de Exponentes en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><code>a^m × a^n = a^(m+n)</code> (Producto de bases iguales).</li>" +
                "<li><code>a^m / a^n = a^(m-n)</code> (Cociente de bases iguales, a ≠ 0).</li>" +
                "<li><code>(a^m)^n = a^(m×n)</code> (Potencia de potencia).</li>" +
                "<li><code>a^(-n) = 1 / a^n</code> (Exponente negativo, a ≠ 0).</li>" +
                "<li><code>a^(m/n) = ⁿ√(a^m)</code> (Exponente fraccionario).</li>" +
                "<li><code>a⁰ = 1</code> (para todo a ≠ 0).</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Simplificar:</em> <code>E = [2^(n+4) - 2^(n+1)] / 2^(n+2)</code>.<br>" +
                "• Factorizamos el término común 2^n: E = [2^n·(2⁴ - 2¹)] / [2^n·(2²)].<br>" +
                "• Simplificamos 2^n: E = (16 - 2) / 4 = 14 / 4 = <strong>7/2 = 3.5</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Ecuación Exponencial):</strong></p>" +
                "<p><em>Resolver:</em> <code>3^(2x - 1) = 81^(x - 2)</code>.<br>" +
                "• Expresamos en base común 3: 81 = 3⁴  ⇒  3^(2x - 1) = [3⁴]^(x - 2) = 3^(4x - 8).<br>" +
                "• Bases iguales, exponentes iguales: 2x - 1 = 4x - 8  ⇒  8 - 1 = 4x - 2x  ⇒  7 = 2x  ⇒  <strong>x = 7/2</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para resolver ecuaciones exponenciales la técnica fundamental consiste en homogeneizar las bases mediante descomposición en factores primos.</p>");
    }

    private void construirAlgebraPolinomios(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> En un polinomio P(x, y) = 3x^(a+2) y^(b-1) + 5x^(a+1) y^(b+3), ¿qué significa calcular su Grado Absoluto y cómo se determinan sus grados relativos respecto a cada variable?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Grados de un Polinomio:</strong></p>" +
                "<ul>" +
                "<li><strong>Grado Relativo (GR):</strong> Mayor exponente de la variable analizada en el polinomio.</li>" +
                "<li><strong>Grado Absoluto (GA):</strong> Mayor suma de exponentes de las variables en uno de sus términos monomios.</li>" +
                "</ul>" +
                "<p><strong>2. Polinomios Especiales:</strong></p>" +
                "<ul>" +
                "<li><strong>Homogéneo:</strong> Todos sus términos poseen exactamente el mismo grado absoluto.</li>" +
                "<li><strong>Ordenado:</strong> Los exponentes de una variable van en orden estrictamente creciente o decreciente.</li>" +
                "<li><strong>Completo:</strong> Presenta todos los exponentes desde el mayor hasta el término independiente (grado 0).</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Si el monomio <code>M(x, y) = 4·x^(2a+1)·y^(3b-2)</code> tiene GR(x) = 9 y GA(M) = 16, hallar a × b.<br>" +
                "• GR(x) = 2a + 1 = 9  ⇒  2a = 8  ⇒  <strong>a = 4</strong>.<br>" +
                "• GA(M) = (2a + 1) + (3b - 2) = 9 + (3b - 2) = 16  ⇒  3b + 7 = 16  ⇒  3b = 9  ⇒  <strong>b = 3</strong>.<br>" +
                "• Piden: a × b = 4 × 3 = <strong>12</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En polinomios completos de una sola variable el número total de términos siempre es igual al grado absoluto más uno: N° términos = Grado + 1.</p>");
    }

    private void construirAlgebraProductosNotables(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta de Reto:</strong> Si la suma de dos números es a + b = 5 y su producto es a·b = 6, ¿es posible calcular a² + b² y a³ + b³ de inmediato sin calcular individualmente cuánto vale a y cuánto vale b?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Identidades Fundamentales en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><code>(a + b)² = a² + 2ab + b²</code> (Trinomio cuadrado perfecto).</li>" +
                "<li><code>(a - b)² = a² - 2ab + b²</code>.</li>" +
                "<li><code>(a + b)(a - b) = a² - b²</code> (Diferencia de cuadrados).</li>" +
                "<li><code>(a + b)² + (a - b)² = 2(a² + b²)</code> (1ra Identidad de Legendre).</li>" +
                "<li><code>(a + b)² - (a - b)² = 4ab</code> (2da Identidad de Legendre).</li>" +
                "<li><code>(a + b)³ = a³ + b³ + 3ab(a + b)</code> (Identidad de Cauchy).</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra):</strong> Dados a + b = 5 y a·b = 6:<br>" +
                "• Elevamos al cuadrado: (a + b)² = 5²  ⇒  a² + 2ab + b² = 25  ⇒  a² + 2(6) + b² = 25  ⇒  a² + b² = 25 - 12 = <strong>13</strong>.<br>" +
                "• Elevamos al cubo (Cauchy): (a + b)³ = a³ + b³ + 3ab(a + b)  ⇒  5³ = a³ + b³ + 3(6)(5)  ⇒  125 = a³ + b³ + 90  ⇒  a³ + b³ = 125 - 90 = <strong>35</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Los productos notables son fórmulas algebraicas que permiten obtener multiplicaciones de polinomios por simple inspección, sin realizar la propiedad distributiva término a término.</p>");
    }

    private void construirAlgebraDivision(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> ¿Cómo dividir (4x⁴ + 13x³ - x² + 2x + 1) entre (x² + 3x - 1) de manera sistemática y cómo hallar el residuo sin realizar toda la división larga?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Algoritmo de Horner en Pizarra:</strong> Esquema con coeficientes ordenados y completos del dividendo y divisor (cambiando de signo a los términos secundarios del divisor).</p>" +
                "<p><strong>2. Teorema del Resto (Descartes):</strong> Para divisores de primer grado (ax + b = 0  ⇒  x = -b/a), el residuo R es igual al valor numérico del dividendo evaluado en dicha raíz: <code>R = P(-b/a)</code>.</p>" +
                "<p><strong>3. Problema Modelo (Teorema del Resto en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Hallar el resto de dividir: <code>P(x) = (2x - 3)⁴ + (x - 1)⁵ + 7</code> entre <code>(x - 2)</code>.<br>" +
                "• Igualamos divisor a cero: x - 2 = 0  ⇒  <strong>x = 2</strong>.<br>" +
                "• Reemplazamos en el dividendo: R = P(2) = (2·2 - 3)⁴ + (2 - 1)⁵ + 7 = (4 - 3)⁴ + (1)⁵ + 7 = 1⁴ + 1 + 7 = 1 + 1 + 7 = <strong>9</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El Teorema del Resto permite calcular de forma instantánea el residuo de una división polinómica sin necesidad de calcular el cociente.</p>");
    }

    private void construirAlgebraFactorizacion(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> ¿Cómo transformar una suma de términos algebraicos como 6x² + 7x - 5 en una multiplicación de factores primos de primer grado?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Métodos de Factorización en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Factor Común:</strong> Extraer el MCD de los coeficientes y las variables repetidas con su menor exponente.</li>" +
                "<li><strong>Aspa Simple:</strong> Para trinomios de la forma Ax² + Bx + C. Descomponer extremos A y C de modo que la suma cruzada coincida con B.</li>" +
                "<li><strong>Identidades:</strong> Reconocer diferencias de cuadrados y trinomios cuadrados perfectos.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo (Aspa Simple Resuelto en Pizarra):</strong></p>" +
                "<p><em>Factorizar:</em> <code>6x² + 7x - 5</code>.<br>" +
                "• Descomponemos 6x² en (3x) × (2x).<br>" +
                "• Descomponemos -5 en (+5) × (-1).<br>" +
                "• Verificación cruzada: (3x)(-1) + (2x)(5) = -3x + 10x = <strong>+7x</strong> (coincide con el término central).<br>" +
                "• Factores agrupados horizontalmente: <strong>(3x + 5)(2x - 1)</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Factorizar es el proceso inverso al producto notable; descompone una expresión en factores algebraicos irreductibles.</p>");
    }

    private void construirAlgebraEcuaciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> Una ecuación cuadrática describe la trayectoria de un proyectil o las ganancias de un negocio. ¿Cómo predecir si una ecuación de 2do grado tendrá soluciones reales distintas, iguales o complejas antes de resolverla?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Fórmula General Cuadrática:</strong> <code>a·x² + b·x + c = 0</code> (a ≠ 0).<br>" +
                "<code>x = [-b ± √(b² - 4ac)] / (2a)</code></p>" +
                "<p><strong>2. Discriminante (Δ = b² - 4ac):</strong></p>" +
                "<ul>" +
                "<li>Si Δ &gt; 0: Dos raíces reales y distintas (x₁ ≠ x₂).</li>" +
                "<li>Si Δ = 0: Dos raíces reales e iguales (raíz doble: x₁ = x₂ = -b/(2a)).</li>" +
                "<li>Si Δ &lt; 0: No tiene raíces reales (raíces complejas conjugadas).</li>" +
                "</ul>" +
                "<p><strong>3. Teorema de Cardano-Viète:</strong> Suma de raíces: <code>x₁ + x₂ = -b / a</code>. Producto: <code>x₁ × x₂ = c / a</code>.</p>" +
                "<p><strong>4. Problema Modelo 1 (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Resolver:</em> <code>2x² - 7x + 3 = 0</code>.<br>" +
                "• Δ = (-7)² - 4(2)(3) = 49 - 24 = 25 (Δ &gt; 0).<br>" +
                "• x = [7 ± √25] / (2·2) = [7 ± 5] / 4.<br>" +
                "• x₁ = (7 + 5)/4 = 12/4 = <strong>3</strong>; x₂ = (7 - 5)/4 = 2/4 = <strong>1/2</strong>. C.S. = {1/2, 3}.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El signo del discriminante define la naturaleza geométrica de la parábola respecto al eje x (si la corta en dos puntos, es tangente o no la toca).</p>");
    }

    private void construirAlgebraInecuaciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Al multiplicar ambos miembros de una desigualdad por un número negativo (por ejemplo -2 &lt; 3 multiplicado por -1), ¿qué sucede con el sentido de la desigualdad y por qué?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Propiedades de Desigualdades:</strong> Si a &lt; b y c &lt; 0, entonces <code>a·c &gt; b·c</code> (se invierte el sentido).</p>" +
                "<p><strong>2. Método de los Puntos Críticos (Inecuaciones Cuadráticas):</strong></p>" +
                "<ul>" +
                "<li>Paso 1: Colocar la inecuación en forma canónica (P(x) &gt; 0 o P(x) &lt; 0).</li>" +
                "<li>Paso 2: Factorizar e igualar cada factor a cero para hallar los puntos críticos.</li>" +
                "<li>Paso 3: Ubicar los puntos en la recta real y colocar los signos alternados (+), (-), (+) de derecha a izquierda.</li>" +
                "<li>Paso 4: Si la inecuación es &gt; 0 tomamos las zonas (+); si es &lt; 0 tomamos las zonas (-).</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong></p>" +
                "<p><em>Resolver:</em> <code>x² - 5x + 6 &lt; 0</code>.<br>" +
                "• Factorizamos: (x - 2)(x - 3) &lt; 0.<br>" +
                "• Puntos críticos: x = 2, x = 3.<br>" +
                "• Intervalos en la recta: (-∞, 2) [+], (2, 3) [-], (3, +∞) [+].<br>" +
                "• Como pide &lt; 0 elegimos la zona negativa: <strong>C.S. = ⟨2, 3⟩ = (2, 3)</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En inecuaciones cuadráticas estrictas (&lt; o &gt;) los extremos son abiertos, mientras que con desigualdades no estrictas (≤ o ≥) los extremos son cerrados.</p>");
    }

    private void construirAlgebraSistemas(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> En una granja hay gallinas y conejos. Se cuentan 35 cabezas y 94 patas. ¿Cuántas gallinas y cuántos conejos hay exactamente en la granja?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Planteamiento de Sistema de Ecuaciones 2×2:</strong></p>" +
                "<p>Sean g = número de gallinas (2 patas), c = número de conejos (4 patas):<br>" +
                "• Ecuación 1 (Cabezas): <code>g + c = 35</code><br>" +
                "• Ecuación 2 (Patas): <code>2g + 4c = 94</code></p>" +
                "<p><strong>2. Métodos de Resolución:</strong> Reducción (eliminación), Sustitución, Igualación y Determinantes (Cramer).</p>" +
                "<p><strong>3. Resolución por Reducción en Pizarra:</strong><br>" +
                "• Multiplicamos Ec 1 por -2: -2g - 2c = -70.<br>" +
                "• Sumamos con Ec 2: (-2g - 2c) + (2g + 4c) = -70 + 94  ⇒  2c = 24  ⇒  <strong>c = 12 conejos</strong>.<br>" +
                "• Reemplazamos: g + 12 = 35  ⇒  <strong>g = 23 gallinas</strong>.<br>" +
                "• Comprobación: 23(2) + 12(4) = 46 + 48 = 94 patas.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El método de reducción es el más directo cuando se multiplican una o ambas ecuaciones por factores que igualan en valor absoluto los coeficientes de una incógnita pero con signos opuestos.</p>");
    }

    private void construirAlgebraGenerica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Reto algebraico directo sobre <em>" + tema + "</em> (" + grado + "): formalización simbólica de relaciones cuantitativas, traducción al lenguaje matemático y determinación del conjunto solución.</p>");
        dto.setDesarrolloDesc("<p><strong>1. Propiedades y Leyes Algebraicas de " + tema + ":</strong></p>" +
                "<ul>" +
                "<li>Axiomas de los Números Reales: clausura, asociatividad, conmutatividad y distributividad.</li>" +
                "<li>Regla de Signos y Jerarquía: potencias → multiplicaciones → adiciones.</li>" +
                "<li>Ecuación Canónica y Despeje: transposición de términos conservando la equivalencia.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> Resolver la ecuación fraccionaria: <code>(2x - 1) / 3 - (x - 2) / 4 = 5/6</code>.<br>" +
                "<em>Solución paso a paso:</em><br>" +
                "• MCM de denominadores (3, 4, 6) = 12. Multiplicamos toda la ecuación por 12:<br>" +
                "• 12 × [(2x - 1) / 3] - 12 × [(x - 2) / 4] = 12 × [5 / 6]<br>" +
                "• 4(2x - 1) - 3(x - 2) = 2(5)<br>" +
                "• 8x - 4 - 3x + 6 = 10  ⇒  5x + 2 = 10  ⇒  5x = 8  ⇒  <strong>x = 8/5 = 1.6</strong>.<br>" +
                "• <strong>Conjunto Solución: C.S. = {8/5}</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Sistema Lineal en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Hallar x e y en: <code>{ 3x + 2y = 19 ; 2x - y = 8 }</code>.<br>" +
                "• Multiplicamos la segunda ecuación por 2: 4x - 2y = 16.<br>" +
                "• Sumamos miembro a miembro: (3x + 2y) + (4x - 2y) = 19 + 16  ⇒  7x = 35  ⇒  <strong>x = 5</strong>.<br>" +
                "• Reemplazamos: 2(5) - y = 8  ⇒  10 - y = 8  ⇒  <strong>y = 2</strong>. Comprobación: 3(5) + 2(2) = 15 + 4 = 19.</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave:</strong><br>" +
                "1) Resolver 5(x - 3) = 2(x + 6). (Rpta: 5x - 15 = 2x + 12 ⇒ 3x = 27 ⇒ x = 9).<br>" +
                "2) Factorizar x² - 9x + 20. (Rpta: (x - 4)(x - 5)).</p>");
        dto.setCierreDesc("<p><strong>Síntesis:</strong> Para resolver expresiones algebraicas, la homogeneización de denominadores con el MCM y la verificación del conjunto solución garantizan un resultado exacto.</p>");
    }

    // =========================================================================
    // IMPLEMENTACIONES DETALLADAS: QUÍMICA
    // =========================================================================

    private void construirQuimicaBalanceEcuaciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> En la combustión del gas propano de cocina o la corrosión de un clavo de hierro, la materia no desaparece. ¿Cómo expresar matemáticamente la Ley de Conservación de la Masa de Lavoisier para que el número de átomos en reactantes sea idéntico al de productos?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Fundamento Teórico y Ley de Lavoisier en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><em>Ley de Conservación de la Masa:</em> En toda reacción química ordinaria, la masa total de los reactantes es exactamente igual a la masa total de los productos: <code>∑ m(reactantes) = ∑ m(productos)</code>.</li>" +
                "<li><em>Regla de coeficientes:</em> Solo se modifican los coeficientes estequiométricos (números enteros delante de cada fórmula); <strong>nunca se alteran los subíndices</strong> de las fórmulas moleculares.</li>" +
                "<li><em>Orden práctico para el método del tanteo:</em> 1° Metales → 2° No metales → 3° Hidrógenos → 4° Oxígenos (el oxígeno sirve de comprobación automática).</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Balance por Tanteo Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> Balancear por el método de tanteo la combustión completa del gas propano y calcular la suma de todos los coeficientes estequiométricos:<br>" +
                "<code>__ C₃H₈ + __ O₂ → __ CO₂ + __ H₂O</code><br>" +
                "<em>Procedimiento sistemático en pizarra:</em><br>" +
                "• <strong>Paso 1 (Carbono):</strong> 3 átomos de C a la izquierda (en C₃H₈) ⇒ colocamos coeficiente <strong>3</strong> delante de CO₂: <code>C₃H₈ + O₂ → 3 CO₂ + H₂O</code>.<br>" +
                "• <strong>Paso 2 (Hidrógeno):</strong> 8 átomos de H a la izquierda (en C₃H₈) ⇒ colocamos coeficiente <strong>4</strong> delante de H₂O (porque 4 × 2 = 8): <code>C₃H₈ + O₂ → 3 CO₂ + 4 H₂O</code>.<br>" +
                "• <strong>Paso 3 (Oxígeno):</strong> A la derecha tenemos 3(2) + 4(1) = 6 + 4 = 10 átomos de O. Por tanto, a la izquierda colocamos 10 / 2 = <strong>5</strong> delante de O₂.<br>" +
                "• <strong>Ecuación Balanceada:</strong> <code>1 C₃H₈ + 5 O₂ → 3 CO₂ + 4 H₂O</code>.<br>" +
                "• <em>Suma de coeficientes:</em> 1 + 5 + 3 + 4 = <strong>13</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Balance Redox y Agentes Resuelto en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Balancear por el método del número de oxidación y determinar el agente oxidante y agente reductor:<br>" +
                "<code>__ Cu + __ HNO₃ → __ Cu(NO₃)₂ + __ NO + __ H₂O</code><br>" +
                "<em>Procedimiento paso a paso:</em><br>" +
                "• Estados de Oxidación que cambian: Cu⁰ pasa a Cu⁺² (pierde 2 e⁻ ⇒ <strong>Oxidación</strong>). Nitrógeno N⁺⁵ pasa a N⁺² en NO (gana 3 e⁻ ⇒ <strong>Reducción</strong>).<br>" +
                "• Balance de electrones transferidos: Multiplicamos Cu por 3 y N por 2 (mínimo común = 6 electrones transferidos).<br>" +
                "• Ajuste de nitrógenos no redox (en aniones nitrato): 3 Cu(NO₃)₂ tiene 6 N + 2 N en NO = 8 N en total ⇒ colocamos 8 delante de HNO₃.<br>" +
                "• Ajuste de H y O: 8 H producen 4 H₂O. Comprobación de O: 8(3) = 24 a la izquierda; 3(6) + 2(1) + 4(1) = 18 + 2 + 4 = 24 a la derecha (balanceado).<br>" +
                "• <strong>Ecuación Balanceada:</strong> <code>3 Cu + 8 HNO₃ → 3 Cu(NO₃)₂ + 2 NO + 4 H₂O</code>.<br>" +
                "• <strong>Agente reductor:</strong> Cu⁰ (se oxida) ; <strong>Agente oxidante:</strong> HNO₃ (se reduce). Suma de coeficientes = 3 + 8 + 3 + 2 + 4 = <strong>20</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave para el Cuaderno:</strong><br>" +
                "1) Balancear por tanteo: <code>Al + O₂ → Al₂O₃</code>. (Rpta: 4 Al + 3 O₂ → 2 Al₂O₃; Suma de coeficientes = 4 + 3 + 2 = 9).<br>" +
                "2) Balancear: <code>Fe + HCl → FeCl₃ + H₂</code>. (Rpta: 2 Fe + 6 HCl → 2 FeCl₃ + 3 H₂; Suma = 2 + 6 + 2 + 3 = 13).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El balance químico asegura que ningún átomo se cree ni se destruya. En el método del tanteo el orden metal-nometal-hidrógeno-oxígeno agiliza el cálculo, mientras que en redox la igualdad de electrones transferidos determina los coeficientes.</p>");
    }

    private void construirQuimicaReacciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Al encender un fósforo o la hornilla de gas, ¿cómo se representan químicamente las transformaciones donde los átomos no se crean ni destruyen, sino que se reorganizan cumpliendo la Ley de Conservación de la Masa de Lavoisier?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Clasificación de Reacciones Químicas:</strong></p>" +
                "<ul>" +
                "<li><strong>Síntesis (Adición):</strong> A + B → AB. Ej: <code>2H₂ + O₂ → 2H₂O</code>.</li>" +
                "<li><strong>Descomposición:</strong> AB → A + B. Ej: <code>2KClO₃ → 2KCl + 3O₂</code>.</li>" +
                "<li><strong>Desplazamiento Simple:</strong> A + BC → AC + B. Ej: <code>Zn + 2HCl → ZnCl₂ + H₂↑</code>.</li>" +
                "<li><strong>Doble Desplazamiento (Metátesis):</strong> AB + CD → AD + CB. Ej: <code>AgNO₃ + NaCl → AgCl↓ + NaNO₃</code>.</li>" +
                "<li><strong>Combustión Completa:</strong> Hidrocarburo + O₂ → CO₂ + H₂O + Calor.</li>" +
                "</ul>" +
                "<p><strong>2. Balance de Reacciones por Método Redox en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Oxidación:</strong> Pérdida de electrones; el Estado de Oxidación (E.O.) aumenta. (Sustancia oxidada = Agente Reductor).</li>" +
                "<li><strong>Reducción:</strong> Ganancia de electrones; el Estado de Oxidación (E.O.) disminuye. (Sustancia reducida = Agente Oxidante).</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo (Balance Redox en Pizarra):</strong></p>" +
                "<p><em>Balancear:</em> <code>HNO₃ + H₂S → NO + S + H₂O</code>.<br>" +
                "• E.O. de elementos que cambian: N⁺⁵ pasa a N⁺² (Gana 3 e⁻ ⇒ Reducción); S⁻² pasa a S⁰ (Pierde 2 e⁻ ⇒ Oxidación).<br>" +
                "• Igualamos electrones transferidos: Multiplicamos la semirreacción de N por 2 y la de S por 3 (total 6 e⁻ transferidos).<br>" +
                "• Ecuación balanceada: <strong>2HNO₃ + 3H₂S → 2NO + 3S + 4H₂O</strong>.<br>" +
                "• Coeficientes: 2, 3, 2, 3, 4. Suma de coeficientes = 14. Agente oxidante: HNO₃; Agente reductor: H₂S.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En toda reacción Redox el número total de electrones cedidos por el agente reductor debe ser exactamente igual al número total de electrones captados por el agente oxidante.</p>");
    }

    private void construirQuimicaEstequiometria(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> Si reaccionan 64 gramos de gas metano (CH₄) con suficiente oxígeno en la combustión, ¿cuántos gramos de dióxido de carbono (CO₂) y agua líquida se formarán?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Masas Molares Atómicas (Masa Atómica en g/mol):</strong> C = 12, H = 1, O = 16. CH₄ = 12 + 4(1) = 16 g/mol; O₂ = 32 g/mol; CO₂ = 12 + 32 = 44 g/mol; H₂O = 18 g/mol.</p>" +
                "<p><strong>2. Ecuación Química Balanceada:</strong> <code>CH₄ + 2O₂ → CO₂ + 2H₂O</code>.</p>" +
                "<p>• Proporción molar: 1 mol CH₄ (16 g) + 2 mol O₂ (64 g) → 1 mol CO₂ (44 g) + 2 mol H₂O (36 g).<br>" +
                "• Ley de Lavoisier: 16 g + 64 g = 80 g reactantes = 44 g + 36 g = 80 g productos.</p>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong> Para m = 64 g de CH₄:<br>" +
                "• Moles de CH₄ = 64 g / 16 g/mol = 4 moles.<br>" +
                "• Moles de CO₂ formados = 4 moles × (1 mol CO₂ / 1 mol CH₄) = 4 moles.<br>" +
                "• Masa de CO₂ = 4 moles × 44 g/mol = <strong>176 gramos de CO₂</strong>.<br>" +
                "• Masa de H₂O = 4 moles × 2 × 18 g/mol = <strong>144 gramos de H₂O</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para realizar cualquier cálculo estequiométrico es condición indispensable que la ecuación química se encuentre previamente balanceada.</p>");
    }

    private void construirQuimicaAtomo(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Si el átomo de un elemento tiene número de masa A = 65 y en su núcleo contiene 35 neutrones, ¿cuántos protones y electrones tiene en estado neutro y qué ión formará si pierde 2 electrones?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Estructura del Núcleo y la Zona Extranuclear:</strong></p>" +
                "<ul>" +
                "<li><code>A = Z + n°</code> (Número de masa = Protones + Neutrones).</li>" +
                "<li>En átomo neutro: <code>#p⁺ = #e⁻ = Z</code>.</li>" +
                "<li>Iones: Catión (+q, pierde electrones: #e⁻ = Z - q); Anión (-q, gana electrones: #e⁻ = Z + q).</li>" +
                "</ul>" +
                "<p><strong>2. Números Cuánticos (n, l, m_l, m_s):</strong></p>" +
                "<ul>" +
                "<li>Principal (n = 1, 2, 3...): Nivel de energía.</li>" +
                "<li>Secundario (l = 0(s), 1(p), 2(d), 3(f)): Subnivel o forma geométrica.</li>" +
                "<li>Magnético (m_l = -l ... 0 ... +l): Orientación espacial del orbital.</li>" +
                "<li>Spin (m_s = +1/2, -1/2): Sentido de giro del electrón.</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong> Caso inicial A = 65, n = 35:<br>" +
                "• Z = A - n = 65 - 35 = <strong>30 protones</strong> (Zinc: Zn).<br>" +
                "• En estado neutro: #e⁻ = 30.<br>" +
                "• Como catión divalente (Zn²⁺): #e⁻ = 30 - 2 = <strong>28 electrones</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El número atómico Z es la huella digital del elemento químico; los cambios químicos solo involucran la ganancia o pérdida de electrones de la zona extranuclear, el núcleo permanece inalterado.</p>");
    }

    private void construirQuimicaTablaPeriodica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta de Análisis:</strong> ¿Por qué los elementos del grupo IA (metales alcalinos) reaccionan violentamente con el agua liberando hidrógeno, mientras que los gases nobles son prácticamente inertes?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Ley Periódica Moderna (Moseley):</strong> Las propiedades químicas de los elementos son función periódica de sus números atómicos crecientes (Z).</p>" +
                "<p><strong>2. Organización de la Tabla Periódica:</strong></p>" +
                "<ul>" +
                "<li><strong>Periodos (7 filas horizontales):</strong> Indican el número de niveles energéticos ocupados.</li>" +
                "<li><strong>Grupos o Familias (18 columnas):</strong> Mismo número de electrones de valencia y propiedades químicas análogas.</li>" +
                "</ul>" +
                "<p><strong>3. Propiedades Periódicas en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Radio Atómico: Aumenta hacia abajo y hacia la izquierda.</li>" +
                "<li>Electronegatividad y Energía de Ionización: Aumentan hacia arriba y hacia la derecha (Flúor es el elemento más electronegativo: EN = 4.0).</li>" +
                "</ul>" +
                "<p><strong>4. Problema Modelo (Ubicación en la Tabla en Pizarra):</strong> Para Z = 17 (Cloro):<br>" +
                "• Configuración: 1s² 2s² 2p⁶ 3s² 3p⁵.<br>" +
                "• Mayor nivel: n = 3 ⇒ <strong>Periodo 3</strong>.<br>" +
                "• Electrones en el último nivel (valencia): 2 + 5 = 7 ⇒ <strong>Grupo VIIA (Grupo 17 - Halógenos)</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La configuración electrónica en el último nivel de energía determina la reactividad y la ubicación exacta de cualquier elemento químico en la tabla periódica.</p>");
    }

    private void construirQuimicaEnlace(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> ¿Por qué la sal común (NaCl) funde a más de 800 °C y conduce electricidad disuelta en agua, mientras que el azúcar común (C₁₂H₂₂O₁₁) funde a baja temperatura y no conduce electricidad?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Regla del Octeto de Lewis:</strong> Los átomos buscan alcanzar la configuración electrónica estable de gas noble con 8 electrones en su capa de valencia.</p>" +
                "<p><strong>2. Tipos de Enlaces Químicos:</strong></p>" +
                "<ul>" +
                "<li><strong>Enlace Iónico (Electrovalente):</strong> Transferencia de electrones entre metal y no metal (ΔEN ≥ 1.7). Forman redes cristalinas sólidas, altos puntos de fusión.</li>" +
                "<li><strong>Enlace Covalente:</strong> Compartición de pares de electrones entre no metales (ΔEN &lt; 1.7). Apolar (ΔEN = 0) o Polar (0 &lt; ΔEN &lt; 1.7).</li>" +
                "<li><strong>Enlace Metálico:</strong> Red de cationes inmersos en un mar de electrones deslocalizados.</li>" +
                "</ul>" +
                "<p><strong>3. Estructuras de Lewis en Pizarra:</strong> Esquema con puntos y aspas para H₂O, CO₂ y NaCl.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La diferencia de electronegatividad entre los átomos combinados determina la naturaleza del enlace y las propiedades macroscópicas de las sustancias.</p>");
    }

    private void construirQuimicaNomenclatura(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> ¿Cuál es la diferencia química entre el monóxido de carbono (CO, gas letal) y el dióxido de carbono (CO₂, gas de nuestra respiración) y cómo se nombran según las normas IUPAC?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Estados de Oxidación Comunes:</strong> Oxígeno = -2 (excepto peróxidos: -1); Hidrógeno = +1 (excepto hidruros metálicos: -1).</p>" +
                "<p><strong>2. Funciones Químicas Inorgánicas en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Metal + O₂ → <strong>Óxido Básico</strong> (Ej: Na₂O, CaO, Fe₂O₃).</li>" +
                "<li>No Metal + O₂ → <strong>Óxido Ácido (Anhídrido)</strong> (Ej: CO₂, SO₃).</li>" +
                "<li>Óxido Básico + H₂O → <strong>Hidróxido</strong> (Presencia de grupo oxidrilo OH⁻. Ej: Ca(OH)₂, NaOH).</li>" +
                "<li>Óxido Ácido + H₂O → <strong>Ácido Oxácido</strong> (Ej: H₂SO₄, HNO₃).</li>" +
                "<li>Ácido + Base → <strong>Sal + H₂O</strong> (Reacción de neutralización).</li>" +
                "</ul>" +
                "<p><strong>3. Ejemplos de Formulación en Pizarra:</strong> Formulación y nomenclatura tradicional, Stock y sistemática (IUPAC) de óxidos de hierro (FeO: óxido ferroso / óxido de hierro (II); Fe₂O₃: óxido férrico / óxido de hierro (III)).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En todo compuesto químico neutro la suma algebraica de los estados de oxidación de todos sus átomos constituyentes debe ser estrictamente igual a cero (∑ E.O. = 0).</p>");
    }

    private void construirQuimicaGases(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Un balón de gas de 20 litros soporta una presión de 5 atmósferas a 27 °C. Si se calienta accidentalmente a 127 °C, ¿cuál será la nueva presión en su interior?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Ecuación Universal de los Gases Ideales en Pizarra:</strong></p>" +
                "<p><code>P × V = n × R × T</code></p>" +
                "<p>• R = 0.082 atm·L / (mol·K)  o  62.4 mmHg·L / (mol·K). Temperatura absoluta en Kelvin: <code>T(K) = °C + 273</code>.</p>" +
                "<p><strong>2. Ley General de los Gases (Masa Constante):</strong> <code>(P₁ × V₁) / T₁ = (P₂ × V₂) / T₂</code>.</p>" +
                "<p>• Ley de Gay-Lussac (Volumen constante, proceso isocórico): <code>P₁ / T₁ = P₂ / T₂</code>.</p>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong></p>" +
                "<p>• T₁ = 27 + 273 = 300 K; T₂ = 127 + 273 = 400 K. V = constante (20 L).<br>" +
                "• 5 / 300 = P₂ / 400  ⇒  P₂ = (5 × 400) / 300 = 2000 / 300 = <strong>6.67 atmósferas</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En todas las ecuaciones termodinámicas de los gases ideales la temperatura debe convertirse obligatoriamente a la escala absoluta Kelvin.</p>");
    }

    private void construirQuimicaSoluciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Práctica:</strong> En el laboratorio se disuelven 20 gramos de soda cáustica (NaOH) en agua hasta completar 500 mL de solución. ¿Cuál es la concentración molar (Molaridad) de la disolución resultante?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Componentes de una Solución:</strong> Soluto (fase dispersa en menor proporción) + Solvente (medio dispersante, comúnmente agua).</p>" +
                "<p><strong>2. Unidades Químicas de Concentración en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Molaridad (M):</strong> Moles de soluto por litro de solución: <code>M = n_soluto / V_solución(L) = m_soluto / (MasaMolar × V_L)</code>.</li>" +
                "<li><strong>Normalidad (N):</strong> <code>N = M × θ</code> (para bases θ = # de OH⁻; para ácidos θ = # de H⁺).</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong> NaOH (Masa molar = 23 + 16 + 1 = 40 g/mol).<br>" +
                "• Masa soluto: m = 20 g; Volumen: V = 500 mL = 0.5 Litros.<br>" +
                "• Moles de NaOH: n = 20 g / 40 g/mol = 0.5 moles.<br>" +
                "• Molaridad: M = 0.5 mol / 0.5 L = <strong>1.0 Molar (1 M)</strong>.<br>" +
                "• Normalidad: Como θ = 1 (un grupo OH), N = 1 × 1 = <strong>1.0 Normal (1 N)</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La molaridad es la unidad de concentración estándar en química cuantitativa que vincula directamente la masa molecular del soluto con el volumen total de la disolución.</p>");
    }

    private void construirQuimicaGenerica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> En el estudio de <em>" + tema + "</em> (" + grado + "), ¿cómo se cuantifican las sustancias químicas participantes y qué leyes fundamentales rigen las transformaciones a nivel atómico y molecular?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Fundamentos Químicos y Leyes Ponderales de " + tema + ":</strong></p>" +
                "<ul>" +
                "<li><em>Concepto de Mol y Número de Avogadro:</em> 1 mol = 6.022 × 10²³ partículas elementales. Masa Molar (M̄ en g/mol).</li>" +
                "<li><em>Relación de Moles y Masa:</em> <code>n = m / M̄</code>  (donde n = número de moles, m = masa en gramos, M̄ = masa molar).</li>" +
                "<li><em>Leyes Químicas:</em> Conservación de la masa (Lavoisier) y proporciones definidas (Proust).</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> Se tienen 180 gramos de agua pura (H₂O). Datos: Masas atómicas H = 1 g/mol, O = 16 g/mol.<br>" +
                "Calcular: a) La masa molar del agua, b) El número de moles presentes, c) La cantidad total de moléculas.<br>" +
                "<em>Solución paso a paso:</em><br>" +
                "• a) Masa molar: M̄(H₂O) = 2(1) + 1(16) = <strong>18 g/mol</strong>.<br>" +
                "• b) Moles de agua: n = m / M̄ = 180 g / 18 g/mol = <strong>10 moles de H₂O</strong>.<br>" +
                "• c) Número de moléculas: N = n × N_A = 10 × (6.022 × 10²³) = <strong>6.022 × 10²⁴ moléculas</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Cálculo Estequiométrico en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> En la reacción <code>2 H₂ + O₂ → 2 H₂O</code>, ¿cuántos gramos de oxígeno gaseoso (O₂) se requieren para reaccionar completamente con 8 gramos de hidrógeno (H₂)?<br>" +
                "• Masa molar H₂ = 2 g/mol ⇒ n(H₂) = 8 g / 2 g/mol = 4 moles de H₂.<br>" +
                "• Por estequiometría de la reacción: 2 moles de H₂ reaccionan con 1 mol de O₂.<br>" +
                "• Moles de O₂ requeridos = 4 / 2 = 2 moles de O₂.<br>" +
                "• Masa molar O₂ = 32 g/mol ⇒ Masa de O₂ = 2 mol × 32 g/mol = <strong>64 gramos de O₂</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos para el Cuaderno:</strong><br>" +
                "1) Calcular los moles en 88 g de dióxido de carbono CO₂ (C=12, O=16). (Rpta: M̄=44 g/mol ⇒ n = 88/44 = 2 moles).<br>" +
                "2) ¿Cuántos gramos pesan 3 moles de amoníaco NH₃ (N=14, H=1)? (Rpta: M̄=17 g/mol ⇒ m = 3 × 17 = 51 g).</p>");
        dto.setCierreDesc("<p><strong>Síntesis:</strong> Toda cuantificación en química descansa en la masa molar y el concepto de mol, garantizando la conservación de los átomos en reactantes y productos.</p>");
    }

    // =========================================================================
    // IMPLEMENTACIONES DETALLADAS: TRIGONOMETRÍA
    // =========================================================================

    private void construirTrigonometriaGeometriaAnalitica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> En el diseño de una red vial en el plano cartesiano, una vía principal sigue la ecuación de la recta <code>4x + 3y - 12 = 0</code> y un puesto de control se ubica en el punto <code>P(5, 4)</code>. ¿Cuál es la distancia perpendicular mínima desde el puesto de control hacia la carretera y cuál es la pendiente de una vía perpendicular?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Formulario Central de Geometría Analítica en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Ecuación General de la Recta:</strong> <code>Ax + By + C = 0</code>, con pendiente <code>m = -A / B</code> y punto de corte en eje Y: <code>b = -C / B</code>.</li>" +
                "<li><strong>Condiciones de Paralelismo y Perpendicularidad:</strong><br>" +
                "  • Rectas paralelas: <code>m₁ = m₂</code>.<br>" +
                "  • Rectas perpendiculares: <code>m₁ × m₂ = -1</code>  ⇒  <code>m₂ = -1 / m₁</code>.</li>" +
                "<li><strong>Distancia de un Punto P(x₀, y₀) a una Recta:</strong> <code>d = |A·x₀ + B·y₀ + C| / √(A² + B²)</code>.</li>" +
                "<li><strong>Distancia entre dos puntos:</strong> <code>d = √[(x₂ - x₁)² + (y₂ - y₁)²]</code>  ;  <strong>Punto Medio:</strong> <code>M = ((x₁+x₂)/2 , (y₁+y₂)/2)</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Distancia de Punto a Recta Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> Calcular la distancia del punto <code>P(5, 4)</code> a la recta <code>L: 4x + 3y - 12 = 0</code>.<br>" +
                "<em>Solución paso a paso:</em><br>" +
                "• Identificamos coeficientes: A = 4, B = 3, C = -12. Punto: x₀ = 5, y₀ = 4.<br>" +
                "• Sustituimos en la fórmula de distancia:<br>" +
                "  <code>d = |4(5) + 3(4) - 12| / √(4² + 3²)</code><br>" +
                "  <code>d = |20 + 12 - 12| / √(16 + 9) = |20| / √25 = 20 / 5 = <strong>4 unidades</strong></code>.<br>" +
                "• <em>Resultado:</em> La distancia mínima es exactamente de <strong>4 unidades</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Ecuación de Recta Perpendicular en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Hallar la ecuación de la recta L₂ que pasa por el punto <code>Q(2, -1)</code> y es perpendicular a la recta <code>L₁: 2x - 3y + 6 = 0</code>.<br>" +
                "• Pendiente de L₁: m₁ = -A/B = -2 / (-3) = <strong>2/3</strong>.<br>" +
                "• Como L₂ ⊥ L₁, su pendiente es la inversa negativa: m₂ = -1 / (2/3) = <strong>-3/2</strong>.<br>" +
                "• Ecuación punto-pendiente de L₂: <code>y - y₁ = m₂(x - x₁)</code><br>" +
                "  <code>y - (-1) = (-3/2)(x - 2)</code>  ⇒  <code>2(y + 1) = -3(x - 2)</code><br>" +
                "  <code>2y + 2 = -3x + 6</code>  ⇒  <strong>3x + 2y - 4 = 0</strong> (Ecuación general).</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave para los Estudiantes:</strong><br>" +
                "1) Calcular la distancia de A(1, 2) a la recta 3x + 4y - 1 = 0. (Rpta: d = |3(1) + 4(2) - 1| / 5 = |10|/5 = 2 u).<br>" +
                "2) Hallar la pendiente de la recta perpendicular a 5x - y + 8 = 0. (Rpta: m₁ = 5 ⇒ m₂ = -1/5).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La geometría analítica unifica el álgebra y la geometría permitiendo calcular distancias perpendiculares e inclinaciones de rectas en el plano cartesiano mediante fórmulas exactas.</p>");
    }

    private void construirTrigonometriaSistemasAngulares(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> En un plano topográfico un ángulo mide 45° sexagesimales. ¿Cuánto mide en el sistema centesimal (grados g) y en radianes (rad)?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Sistemas de Medición Angular en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Sexagesimal (S):</strong> 1 vuelta = 360°. 1° = 60' , 1' = 60''.</li>" +
                "<li><strong>Centesimal (C):</strong> 1 vuelta = 400^g. 1^g = 100^m , 1^m = 100^s.</li>" +
                "<li><strong>Radial (R):</strong> 1 vuelta = 2π rad.</li>" +
                "</ul>" +
                "<p><strong>2. Fórmula de Conversión General:</strong> <code>S / 180 = C / 200 = R / π</code>  o simplificada: <code>S / 9 = C / 10</code>.</p>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong> Convertir S = 45° a Centesimal y Radial:<br>" +
                "• A Centesimal: 45 / 9 = C / 10  ⇒  5 = C / 10  ⇒  <strong>C = 50^g</strong>.<br>" +
                "• A Radianes: 45 / 180 = R / π  ⇒  1/4 = R / π  ⇒  <strong>R = π/4 rad</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El factor de conversión unitario fundamental entre los sistemas convencionales peruanos es (10^g / 9°) o (π rad / 180°).</p>");
    }

    private void construirTrigonometriaRazonesNotables(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> Desde un punto en el suelo a 20 metros de la base de un poste se observa su punto más alto con un ángulo de elevación de 37°. ¿Cuál es la altura del poste?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Razones Trigonométricas en Triángulo Rectángulo (SOH-CAH-TOA):</strong></p>" +
                "<ul>" +
                "<li>sen(θ) = Cateto Opuesto / Hipotenusa ; cos(θ) = Cateto Adyacente / Hipotenusa</li>" +
                "<li>tan(θ) = Cateto Opuesto / Cateto Adyacente ; cot(θ) = Cateto Adyacente / Cateto Opuesto</li>" +
                "</ul>" +
                "<p><strong>2. Triángulos Notables en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>37° y 53°:</strong> Catetos 3k y 4k, Hipotenusa 5k. sen(37°) = 3/5, cos(37°) = 4/5, tan(37°) = 3/4.</li>" +
                "<li><strong>45° y 45°:</strong> Catetos k y k, Hipotenusa k√2. sen(45°) = √2/2, tan(45°) = 1.</li>" +
                "<li><strong>30° y 60°:</strong> Opuesto a 30° es k, adyacente k√3, hipotenusa 2k. sen(30°) = 1/2, tan(30°) = √3/3.</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong> tan(37°) = Altura / 20 m.<br>" +
                "• 3/4 = h / 20  ⇒  h = (3 × 20) / 4 = 60 / 4 = <strong>15 metros de altura</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Las razones trigonométricas son relaciones adimensionales que permiten resolver triángulos y medir distancias inaccesibles mediante ángulos de visión.</p>");
    }

    private void construirTrigonometriaGenerica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Reto trigonométrico sobre <em>" + tema + "</em> (" + grado + "): desde la azotea de un edificio de 24 metros de altura se divisa un objeto en el suelo con un ángulo de depresión de 37°. ¿A qué distancia de la base del edificio se encuentra el objeto?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Marco Teórico y Razones Trigonométricas Fundamentales:</strong></p>" +
                "<ul>" +
                "<li>Teorema de Pitágoras: <code>a² + b² = c²</code> (donde c es la hipotenusa).</li>" +
                "<li>Definiciones: <code>sen(θ) = C.O. / H</code> ; <code>cos(θ) = C.A. / H</code> ; <code>tan(θ) = C.O. / C.A.</code></li>" +
                "<li>Triángulo notable 37° y 53°: catetos proporcionales a 3k y 4k, hipotenusa 5k. tan(37°) = 3/4.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Solución del reto de elevación/depresión:</em><br>" +
                "• Por ángulos alternos internos, el ángulo de elevación desde el suelo es igual al ángulo de depresión = 37°.<br>" +
                "• Planteamiento: <code>tan(37°) = Altura / Distancia horizontal = 24 / d</code>.<br>" +
                "• Sustituimos tan(37°) = 3/4: <code>3/4 = 24 / d  ⇒  3·d = 24 × 4  ⇒  3·d = 96  ⇒  <strong>d = 32 metros</strong></code>.<br>" +
                "• <em>Distancia:</em> El objeto se encuentra a <strong>32 metros</strong> de la base del edificio.</p>" +
                "<p><strong>3. Problema Modelo 2 (Cálculo de Hipotenusa y Razones en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> En un triángulo rectángulo ABC recto en B, los catetos miden AB = 5 cm y BC = 12 cm. Calcular la hipotenusa AC y el valor de <code>E = 13·sen(A) + 12·tan(C)</code>.<br>" +
                "• Hipotenusa: AC = √(5² + 12²) = √(25 + 144) = √169 = <strong>13 cm</strong>.<br>" +
                "• sen(A) = C.O./H = 12/13 ; tan(C) = C.O./C.A. = 5/12.<br>" +
                "• Reemplazamos: E = 13·(12/13) + 12·(5/12) = 12 + 5 = <strong>17</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave:</strong><br>" +
                "1) Si cos(θ) = 4/5 en un triángulo agudo, hallar tan(θ). (Rpta: C.O.=3, C.A.=4 ⇒ tan(θ) = 3/4).<br>" +
                "2) Calcular x en: tan(45°) + 2·sen(30°) = x. (Rpta: 1 + 2(1/2) = 1 + 1 = 2).</p>");
        dto.setCierreDesc("<p><strong>Síntesis:</strong> Las razones trigonométricas relacionan las longitudes de los lados de un triángulo rectángulo con sus ángulos agudos, resolviendo situaciones de distancias inaccesibles.</p>");
    }

    // =========================================================================
    // IMPLEMENTACIONES DETALLADAS: ARITMÉTICA (PRIMARIA Y SECUNDARIA)
    // =========================================================================

    private void construirAritmeticaAproximaciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación de la Vida Cotidiana:</strong> En una tienda comercial un televisor cuesta S/ 1 876 y una refrigeradora cuesta S/ 2 432. Si un cliente desea estimar rápidamente el gasto redondeando a la centena y a la unidad de millar más cercana, ¿cómo se aplican las reglas de aproximación?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Valor Posicional del Sistema Decimal en Pizarra:</strong></p>" +
                "<p>U (Unidades), D (Decenas), C (Centenas), UM (Unidades de Millar), DM (Decenas de Millar).</p>" +
                "<p><strong>2. Reglas Universales de Redondeo / Aproximación:</strong></p>" +
                "<ul>" +
                "<li>Paso 1: Se identifica la cifra del orden al que se desea aproximar.</li>" +
                "<li>Paso 2: Se observa la cifra inmediatamente a su derecha:</li>" +
                "  * Si es <strong>menor que 5</strong> (0, 1, 2, 3, 4): La cifra se mantiene igual y las cifras a la derecha se convierten en ceros.</li>" +
                "  * Si es <strong>5 o mayor que 5</strong> (5, 6, 7, 8, 9): Se suma +1 a la cifra del orden elegido y las cifras a la derecha se convierten en ceros.</li>" +
                "</ul>" +
                "<p><strong>3. Problemas Modelo Resueltos en Pizarra:</strong></p>" +
                "<p>• Aproximar 1 876 a la <em>Decena</em>: Cifra a la derecha es 6 (≥ 5)  ⇒  <strong>1 880</strong>.<br>" +
                "• Aproximar 1 876 a la <em>Centena</em>: Cifra a la derecha es 7 (≥ 5)  ⇒  <strong>1 900</strong>.<br>" +
                "• Aproximar 1 876 a la <em>Unidad de Millar</em>: Cifra a la derecha es 8 (≥ 5)  ⇒  <strong>2 000</strong>.<br>" +
                "• Aproximar 2 432 a la <em>Centena</em>: Cifra a la derecha es 3 (&lt; 5)  ⇒  <strong>2 400</strong>.<br>" +
                "• Aproximar 2 432 a la <em>Unidad de Millar</em>: Cifra a la derecha es 4 (&lt; 5)  ⇒  <strong>2 000</strong>.</p>" +
                "<p><strong>4. Ejercicios para la Pizarra:</strong> 1) Redondear 45 782 a la DM (Rpta: 50 000). 2) Redondear 8 499 a la UM (Rpta: 8 000).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La aproximación permite estimar cantidades de forma rápida en el comercio y la vida diaria sin perder el orden de magnitud del valor real.</p>");
    }

    private void construirAritmeticaOperacionesEnteros(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> Un termómetro en una cámara frigorífica marca -12 °C. Si la temperatura desciende 3 veces esa cantidad por un fallo del sistema y luego sube 15 °C, ¿cuál es la temperatura final registrada?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Ley de Signos en Multiplicación y División en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><code>(+) × (+) = (+)</code>  ;  <code>(-) × (-) = (+)</code> (Signos iguales dan positivo).</li>" +
                "<li><code>(+) × (-) = (-)</code>  ;  <code>(-) × (+) = (-)</code> (Signos contrarios dan negativo).</li>" +
                "<li><code>(+) ÷ (+) = (+)</code>  ;  <code>(-) ÷ (-) = (+)</code>  ;  <code>(+) ÷ (-) = (-)</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Jerarquía de Operaciones Combinadas:</strong> 1° Paréntesis y corchetes, 2° Multiplicaciones y divisiones (de izquierda a derecha), 3° Sumas y restas.</p>" +
                "<p><strong>3. Problemas Modelo Resueltos en Pizarra:</strong></p>" +
                "<p>• Problema 1: Calcular <code>E = (-4) × (-6) + (-36) ÷ (+4) - (-5)</code>.<br>" +
                "  Paso 1: (-4) × (-6) = +24.<br>" +
                "  Paso 2: (-36) ÷ (+4) = -9.<br>" +
                "  Paso 3: -(-5) = +5.<br>" +
                "  Paso 4: E = 24 + (-9) + 5 = 24 - 9 + 5 = <strong>20</strong>.</p>" +
                "<p>• Problema 2: Calcular <code>M = [(-15) ÷ 3] × [(-2) - (+5)]</code>.<br>" +
                "  Paso 1: [(-15) ÷ 3] = -5.<br>" +
                "  Paso 2: [-2 - 5] = -7.<br>" +
                "  Paso 3: M = (-5) × (-7) = <strong>+35</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En operaciones combinadas con signos de agrupación se debe operar desde el paréntesis más interno respetando estrictamente la ley de signos.</p>");
    }

    private void construirAritmeticaFracciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Cotidiana:</strong> Se reparte una pizza: Juan come 3/8 de la pizza y María come 1/4. ¿Qué fracción de la pizza queda para los demás y quién comió más?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Clasificación y Operaciones con Fracciones:</strong></p>" +
                "<ul>" +
                "<li>Homogéneas (mismo denominador): Se suman o restan los numeradores directamente.</li>" +
                "<li>Heterogéneas (distinto denominador): Se calcula el MCM de los denominadores o el producto cruzado: <code>a/b + c/d = (a·d + b·c) / (b·d)</code>.</li>" +
                "<li>Multiplicación: Directa: <code>(a/b) × (c/d) = (a·c) / (b·d)</code>.</li>" +
                "<li>División: Multiplicación por la inversa: <code>(a/b) ÷ (c/d) = (a·d) / (b·c)</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo (Resuelto en Pizarra):</strong></p>" +
                "<p>• Fracción consumida: 3/8 + 1/4 = 3/8 + 2/8 = <strong>5/8 consumido</strong>.<br>" +
                "• Fracción sobrante: 1 - 5/8 = 8/8 - 5/8 = <strong>3/8 queda</strong>.<br>" +
                "• Comparación: 3/8 &gt; 2/8 (1/4)  ⇒  <strong>Juan comió más que María</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Para comparar o sumar fracciones heterogéneas la técnica más eficaz es homogeneizar los denominadores mediante fracciones equivalentes.</p>");
    }

    private void construirAritmeticaDecimales(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> En una compra en el mercado se pagan 3.5 kg de arroz a S/ 4.20 el kilo y 2.4 kg de azúcar a S/ 3.80 el kilo. ¿Cuál es el costo total y cuánto se recibe de vuelto con un billete de S/ 50?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Números Decimales y Operaciones en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Adición y Sustracción: Alinear las comas decimales en columna vertical.</li>" +
                "<li>Multiplicación: Se multiplican como números enteros y al producto final se le coloca la coma contando tantas cifras decimales como la suma de las cifras decimales de ambos factores.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo Resuelto en Pizarra:</strong><br>" +
                "• Arroz: 3.5 × 4.20 = S/ 14.70.<br>" +
                "• Azúcar: 2.4 × 3.80 = S/ 9.12.<br>" +
                "• Total gastado: 14.70 + 9.12 = <strong>S/ 23.82</strong>.<br>" +
                "• Vuelto con S/ 50: 50.00 - 23.82 = <strong>S/ 26.18</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En operaciones con decimales mantener el alineamiento de la coma decimal garantiza la correspondencia exacta de órdenes y centésimos.</p>");
    }

    private void construirAritmeticaDivisibilidad(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> ¿Cómo saber si el número 45 792 es divisible entre 2, 3, 4, 6 o 9 sin necesidad de realizar las divisiones largas?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Criterios de Divisibilidad en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Por 2: Su última cifra es par (0, 2, 4, 6, 8).</li>" +
                "<li>Por 3: La suma de sus cifras es múltiplo de 3.</li>" +
                "<li>Por 4: Sus dos últimas cifras son ceros o forman múltiplo de 4.</li>" +
                "<li>Por 5: Su última cifra es 0 o 5.</li>" +
                "<li>Por 6: Es divisible simultáneamente entre 2 y entre 3.</li>" +
                "<li>Por 9: La suma de sus cifras es múltiplo de 9.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo (Resuelto en Pizarra):</strong> Analizar 45 792:<br>" +
                "• Última cifra = 2 (par)  ⇒  <strong>Sí es divisible entre 2</strong>.<br>" +
                "• Suma de cifras: 4 + 5 + 7 + 9 + 2 = 27 (múltiplo de 3 y de 9)  ⇒  <strong>Divisible entre 3 y entre 9</strong>.<br>" +
                "• Dos últimas cifras: 92 (92 ÷ 4 = 23)  ⇒  <strong>Divisible entre 4</strong>.<br>" +
                "• Es divisible entre 2 y 3  ⇒  <strong>Divisible entre 6</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Los criterios de divisibilidad permiten la factorización inmediata y simplificación de fracciones en aritmética.</p>");
    }

    private void construirAritmeticaMcdMcm(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación de Aplicación:</strong> Se tienen tres cintas de 24 m, 36 m y 60 m de longitud. Se desean cortar en pedazos iguales de la mayor longitud posible sin que sobre nada. ¿Cuánto debe medir cada pedazo y cuántos pedazos se obtendrán en total?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Definiciones en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>MCD (Máximo Común Divisor):</strong> Mayor número que divide exactamente a todos los números del conjunto.</li>" +
                "<li><strong>MCM (Mínimo Común Múltiplo):</strong> Menor múltiplo positivo común a todos los números del conjunto.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo (Descomposición Simultánea en Pizarra):</strong></p>" +
                "<p>MCD de (24 - 36 - 60):<br>" +
                "• Mitad a todos: 12 - 18 - 30 (factor 2)<br>" +
                "• Mitad a todos: 6 - 9 - 15 (factor 2)<br>" +
                "• Tercia a todos: 2 - 3 - 5 (factor 3, quedan números primos entre sí PESI)<br>" +
                "• <strong>MCD = 2 × 2 × 3 = 12 metros</strong> (longitud de cada pedazo).<br>" +
                "• Total de pedazos: 2 + 3 + 5 = <strong>10 pedazos en total</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En problemas de cortes o repartos de máxima capacidad se emplea el MCD; en problemas de encuentros o coincidencias periódicas se emplea el MCM.</p>");
    }

    private void construirAritmeticaProporciones(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Problema de la Vida Real:</strong> Si 6 obreros construyen un muro en 12 días trabajando al mismo ritmo, ¿cuántos obreros se necesitarán para terminar el mismo muro en solo 4 días?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Regla de Tres Simple en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Directa (D.P.):</strong> A más cantidad, más resultado. Multiplicación en aspa: <code>x = (b × c) / a</code>.</li>" +
                "<li><strong>Inversa (I.P.):</strong> A más obreros, MENOS días se tarda. Multiplicación horizontal en línea recta: <code>a × b = c × x</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo (Resuelto en Pizarra):</strong><br>" +
                "• Magnitudes: Obreros (I.P.) Días.<br>" +
                "• 6 obreros → 12 días<br>" +
                "• x obreros → 4 días<br>" +
                "• Operación en línea: 6 × 12 = x × 4  ⇒  72 = 4x  ⇒  <strong>x = 18 obreros</strong> (Se necesitan 18 obreros en total, o 12 obreros más).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Antes de operar cualquier regla de tres se debe determinar obligatoriamente si las magnitudes son directa o inversamente proporcionales.</p>");
    }

    private void construirAritmeticaPorcentajes(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Comercial:</strong> Un par de zapatillas cuesta S/ 250 y tiene un descuento del 20%. Al momento de pagar en caja se añade el 18% del IGV. ¿Cuál es el precio final que paga el cliente?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Concepto de Porcentaje en Pizarra:</strong> <code>P% de N = (P / 100) × N</code>.</p>" +
                "<p><strong>2. Variaciones Porcentuales:</strong></p>" +
                "<ul>" +
                "<li>Descuento del D%: Se paga el (100 - D)% del total.</li>" +
                "<li>Aumento o impuesto del I%: Se paga el (100 + I)% del total.</li>" +
                "</ul>" +
                "<p><strong>3. Problema Modelo (Resuelto en Pizarra):</strong><br>" +
                "• Precio con descuento del 20%: Paca el 80% de S/ 250 = (80/100) × 250 = <strong>S/ 200</strong>.<br>" +
                "• Aplicando IGV del 18%: 118% de S/ 200 = (118/100) × 200 = 118 × 2 = <strong>S/ 236 precio final</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Los porcentajes sucesivos no se suman algebraicamente de forma directa, sino que se aplican sucesivamente sobre los valores residuales.</p>");
    }

    private void construirAritmeticaConjuntos(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> En un aula de 40 estudiantes, 25 juegan fútbol, 18 juegan vóley y 7 practican ambos deportes. ¿Cuántos estudiantes no practican ninguno de estos dos deportes?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Operaciones entre Conjuntos en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Unión (A ∪ B): Elementos que pertenecen a A o a B o a ambos.</li>" +
                "<li>Intersección (A ∩ B): Elementos comunes a A y B.</li>" +
                "<li>Cardinal de la Unión: <code>n(A ∪ B) = n(A) + n(B) - n(A ∩ B)</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Diagrama de Venn-Euler Resuelto en Pizarra:</strong><br>" +
                "• Solo fútbol: 25 - 7 = 18 alumnos.<br>" +
                "• Ambos deportes (intersección): 7 alumnos.<br>" +
                "• Solo vóley: 18 - 7 = 11 alumnos.<br>" +
                "• Total que practica algún deporte: 18 + 7 + 11 = 36 alumnos.<br>" +
                "• No practican ninguno: Total - Unión = 40 - 36 = <strong>4 estudiantes</strong>.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En problemas de conjuntos con diagramas de Venn siempre se debe colocar en primer lugar el dato de la intersección central para deducir las regiones exclusivas.</p>");
    }

    private void construirAritmeticaOperacionesCombinadas(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> En una bodega escolar, un comerciante compra 5 cajas de galletas a S/ 18 cada una y 8 paquetes de jugos a S/ 12 cada uno. Si tenía S/ 250 y le hacen un descuento especial de S/ 15 en caja, ¿cuánto dinero le queda después de pagar?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Jerarquía Estricta de Operaciones Combinadas en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>1° Nivel (Signos de Colección):</strong> Paréntesis <code>( )</code>, corchetes <code>[ ]</code> y llaves <code>{ }</code> (se opera siempre de adentro hacia afuera).</li>" +
                "<li><strong>2° Nivel (Potencias y Radicaciones):</strong> Se resuelven antes de multiplicar o dividir.</li>" +
                "<li><strong>3° Nivel (Multiplicaciones y Divisiones):</strong> Se resuelven en estricto orden <strong>de izquierda a derecha</strong>.</li>" +
                "<li><strong>4° Nivel (Adiciones y Sustracciones):</strong> Se resuelven al final, también de izquierda a derecha.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Operación Numérica Resuelta en Pizarra paso a paso):</strong></p>" +
                "<p><em>Calcular el valor de:</em> <code>E = 48 - [15 + (36 ÷ 6 × 3) - 2³ × 2] + 7</code><br>" +
                "<em>Procedimiento paso a paso en pizarra:</em><br>" +
                "• Paso 1: Resolver dentro del paréntesis de izquierda a derecha: 36 ÷ 6 = 6, luego 6 × 3 = <strong>18</strong>.<br>" +
                "• Paso 2: Resolver la potencia dentro del corchete: 2³ = 8, luego 8 × 2 = <strong>16</strong>.<br>" +
                "• Paso 3: Operar todo lo contenido en el corchete: [15 + 18 - 16] = [33 - 16] = <strong>17</strong>.<br>" +
                "• Paso 4: Operar sumas y restas de izquierda a derecha: E = 48 - 17 + 7 = 31 + 7 = <strong>38</strong>.<br>" +
                "• <strong>Resultado: E = 38</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Contexto Comercial Resuelto en Pizarra):</strong></p>" +
                "<p><em>Solución de la situación de compras inicial:</em><br>" +
                "• Gasto total sin descuento: <code>5 × 18 + 8 × 12</code>.<br>" +
                "• Multiplicaciones primero: 5 × 18 = S/ 90 ; 8 × 12 = S/ 96.<br>" +
                "• Suma del consumo: 90 + 96 = S/ 186.<br>" +
                "• Aplicando el descuento de S/ 15: Total a pagar = 186 - 15 = S/ 171.<br>" +
                "• Dinero sobrante: <code>250 - 171 = <strong>S/ 79</strong></code>.<br>" +
                "• <strong>Respuesta:</strong> Al comerciante le quedan exactamente <strong>S/ 79</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave para los Estudiantes:</strong><br>" +
                "1) Calcular: <code>60 ÷ 5 × 2 + (14 - 3 × 4)²</code>. (Rpta: 12 × 2 + (14 - 12)² = 24 + 2² = 24 + 4 = 28).<br>" +
                "2) Calcular: <code>100 - [4 × (18 - 6) ÷ 3] + 15</code>. (Rpta: 100 - [4 × 12 ÷ 3] + 15 = 100 - [48 ÷ 3] + 15 = 100 - 16 + 15 = 99).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En operaciones combinadas el orden de precedencia matemático es inalterable; resolver multiplicaciones y divisiones antes que sumas y restas evita errores de cálculo.</p>");
    }

    private void construirAritmeticaMultiplosDivisores(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Un profesor desea formar grupos de trabajo iguales con un salón de 36 estudiantes sin que sobre ningún alumno. ¿De cuántas maneras diferentes puede agruparlos y cuáles son los múltiplos y divisores que determinan estas agrupaciones?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Definiciones Teóricas Fundamentales en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Múltiplo de un número:</strong> Es el producto de dicho número por cualquier número natural: <code>M(a) = {a × k | k ∈ ℕ}</code>. Son <strong>infinitos</strong>. El número 0 es múltiplo de todos los números.</li>" +
                "<li><strong>Divisor de un número:</strong> Aquel número que divide exactamente a otra cantidad (residuo = 0): <code>D(a)</code>. Son <strong>finitos</strong>. El número 1 es divisor universal de todos los números.</li>" +
                "<li><strong>Fórmula de Cantidad de Divisores (CD):</strong> Si la descomposición canónica es <code>N = a^α × b^β × c^γ</code>, entonces: <code>CD(N) = (α + 1)(β + 1)(γ + 1)</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> Para el número 36: a) Hallar todos sus divisores, b) Calcular su cantidad de divisores mediante fórmula canónica, c) Hallar la suma de sus 5 primeros múltiplos positivos.<br>" +
                "<em>Solución paso a paso:</em><br>" +
                "• a) Divisores por pares: 1×36, 2×18, 3×12, 4×9, 6×6 ⇒ <code>D(36) = {1, 2, 3, 4, 6, 9, 12, 18, 36}</code> (Tiene 9 divisores).<br>" +
                "• b) Por fórmula canónica: 36 = 4 × 9 = 2² × 3².<br>" +
                "  <code>CD(36) = (2 + 1)(2 + 1) = 3 × 3 = <strong>9 divisores</strong></code> (Coincide exactamente).<br>" +
                "• c) Primeros 5 múltiplos positivos: M⁺(36) = {36, 72, 108, 144, 180}.<br>" +
                "  Suma = 36 + 72 + 108 + 144 + 180 = <strong>540</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Coincidencia de Múltiplos - MCM en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Dos luces intermitentes se encienden: la primera cada 6 segundos y la segunda cada 8 segundos. Si coinciden a las 10:00:00 a.m., ¿cuántos segundos después volverán a encenderse juntas por primera vez?<br>" +
                "• Los instantes de encendido son múltiplos comunes de 6 y 8.<br>" +
                "• M(6) = {6, 12, 18, <strong>24</strong>, 30...} ; M(8) = {8, 16, <strong>24</strong>, 32...}.<br>" +
                "• Menor múltiplo común (MCM): MCM(6, 8) = <strong>24 segundos</strong>.<br>" +
                "• <strong>Respuesta:</strong> Volverán a encenderse juntas exactamente <strong>24 segundos después</strong> (a las 10:00:24 a.m.).</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave:</strong><br>" +
                "1) ¿Cuántos divisores tiene el número 60? (Rpta: 60 = 2² × 3¹ × 5¹ ⇒ CD = (2+1)(1+1)(1+1) = 3 × 2 × 2 = 12 divisores).<br>" +
                "2) Hallar la suma de todos los divisores de 20. (Rpta: D(20) = {1, 2, 4, 5, 10, 20} ⇒ Suma = 42).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Los múltiplos crecen indefinidamente por multiplicación, mientras que los divisores son acotados y permiten la descomposición factorial exacta de los números enteros.</p>");
    }

    private void construirAritmeticaGenerica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Desafío cuantitativo sobre <em>" + tema + "</em> (" + grado + "): en un negocio local se incrementan las ventas en progresión constante cada semana. ¿Cómo modelar matemáticamente este comportamiento para predecir el acumulado del mes?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Marco Teórico y Propiedades Numéricas de " + tema + ":</strong></p>" +
                "<ul>" +
                "<li>Sistemas de Numeración y Operaciones Básicas: Clausura, conmutatividad, asociatividad y distributividad.</li>" +
                "<li>Progresión Aritmética: Término enésimo <code>a_n = a₁ + (n - 1)·r</code> ; Suma de términos <code>S_n = [(a₁ + a_n) / 2] · n</code>.</li>" +
                "<li>Regla de Tres y Proporciones: <code>a / b = c / d  ⇒  a · d = b · c</code>.</li>" +
                "</ul>" +
                "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                "<p><em>Enunciado:</em> En una progresión aritmética el primer término es a₁ = 7 y la razón constante es r = 4. Hallar el término que ocupa la posición número 15 (a₁₅) y la suma de los primeros 15 términos.<br>" +
                "<em>Solución paso a paso:</em><br>" +
                "• Término 15: a₁₅ = a₁ + (15 - 1)·r = 7 + (14)(4) = 7 + 56 = <strong>63</strong>.<br>" +
                "• Suma de los 15 términos: S₁₅ = [(7 + 63) / 2] × 15 = [70 / 2] × 15 = 35 × 15 = <strong>525</strong>.<br>" +
                "• <strong>Respuestas:</strong> El término a₁₅ es <strong>63</strong> y la suma total es <strong>525</strong>.</p>" +
                "<p><strong>3. Problema Modelo 2 (Aplicación Práctica en Pizarra):</strong></p>" +
                "<p><em>Enunciado:</em> Si 15 cuadernos cuestan S/ 90, ¿cuánto costarán 25 cuadernos del mismo tipo?<br>" +
                "• Costo unitario: 90 ÷ 15 = S/ 6 por cuaderno.<br>" +
                "• Costo de 25 cuadernos: 25 × 6 = <strong>S/ 150</strong>.<br>" +
                "• Por proporción: (15 / 90) = (25 / x)  ⇒  15·x = 90 × 25  ⇒  x = 2250 / 15 = <strong>S/ 150</strong>.</p>" +
                "<p><strong>4. Ejercicios Propuestos con Clave para los Estudiantes:</strong><br>" +
                "1) Hallar el término 20 de la serie aritmética: 3, 8, 13, 18... (Rpta: a₁=3, r=5 ⇒ a₂₀ = 3 + 19(5) = 3 + 95 = 98).<br>" +
                "2) Calcular el 15% de S/ 400. (Rpta: (15/100) × 400 = 15 × 4 = S/ 60).</p>");
        dto.setCierreDesc("<p><strong>Síntesis:</strong> Las relaciones aritméticas exactas y el uso de proporciones permiten resolver con precisión problemas cuantitativos y comerciales cotidianos.</p>");
    }

    // =========================================================================
    // IMPLEMENTACIONES DETALLADAS: CIENCIA Y TECNOLOGÍA (PRIMARIA)
    // =========================================================================

    private void construirCienciaSistemaDigestivo(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Cuando masticamos un trozo de pan durante un minuto, sentimos que se vuelve dulce en la boca. ¿Qué sustancia de la saliva produce esta transformación química y qué recorrido siguen los alimentos hasta convertirse en nutrientes para nuestras células?</p>");
        dto.setDesarrolloDesc("<p><strong>1. El Tubo Digestivo y sus Órganos en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Boca:</strong> Digestión mecánica (dientes) y química (enzima ptialina/amilasa salival que degrada almidones). Forma el <em>bolo alimenticio</em>.</li>" +
                "<li><strong>Faringe y Esófago:</strong> Conducción mediante movimientos peristálticos.</li>" +
                "<li><strong>Estómago:</strong> Jugo gástrico (ácido clorhídrico y pepsina). Forma una pasta ácida llamada <em>quimo</em>.</li>" +
                "<li><strong>Intestino Delgado (Duodeno, Yeyuno, Íleon):</strong> Acción de la bilis (hígado) y jugo pancreático (páncreas). Forma el <em>quilo</em>. Aquí ocurre la <strong>absorción de nutrientes</strong> a través de vellosidades intestinales hacia la sangre.</li>" +
                "<li><strong>Intestino Grueso:</strong> Absorción de agua y sales minerales; formación y expulsión de heces (egestión).</li>" +
                "</ul>" +
                "<p><strong>2. Glándulas Anexas:</strong> Glándulas salivales, Hígado (produce la bilis para emulsionar grasas) y Páncreas (insulina y enzimas digestivas).</p>" +
                "<p><strong>3. Esquema de Cuidados y Enfermedades en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><em>Cuidados:</em> Masticar despacio, lavar alimentos, beber 2 litros de agua diarios, evitar comidas irritantes.</li>" +
                "<li><em>Enfermedades comunes:</em> Gastritis (inflamación estomacal por ácido o bacteria H. pylori), caries dental, apendicitis.</li>" +
                "</ul>" +
                "<p><strong>4. Preguntas de Comprobación en Pizarra:</strong> 1) ¿Dónde se absorben los nutrientes? (Rpta: En el intestino delgado). 2) ¿Qué función tiene la bilis? (Rpta: Emulsiona o disuelve las grasas).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La digestión transforma los alimentos complejos en nutrientes simples asimilables por la sangre gracias a la acción combinada de procesos mecánicos y químicos.</p>");
    }

    private void construirCienciaCadenasAlimenticias(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Ecológica en Pizarra:</strong> En un valle agrícola los cazadores eliminan a todas las serpientes. Meses después, la cosecha se arruina por una sobrepoblación masiva de ratones. ¿Por qué ocurrió este desequilibrio y cómo fluye la energía en un ecosistema?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Niveles Tróficos en la Cadena Alimenticia (Pizarra):</strong></p>" +
                "<ul>" +
                "<li><strong>Productores (Autótrofos):</strong> Plantas, algas y cianobacterias. Producen su propio alimento mediante fotosíntesis utilizando luz solar. Base de la cadena.</li>" +
                "<li><strong>Consumidores Primarios (Herbívoros):</strong> Se alimentan de productores. Ej: Conejos, vicuñas, orugas.</li>" +
                "<li><strong>Consumidores Secundarios (Carnívoros de 1er orden):</strong> Se alimentan de herbívoros. Ej: Zorros, serpientes, aves insectívoras.</li>" +
                "<li><strong>Consumidores Terciarios (Superpredadores):</strong> Se alimentan de otros carnívoros. Ej: Cóndor, puma, águila.</li>" +
                "<li><strong>Descomponedores:</strong> Hongos y bacterias. Desintegran restos orgánicos devolviendo minerales al suelo.</li>" +
                "</ul>" +
                "<p><strong>2. Redes Tróficas y Flujo de Energía:</strong> Las cadenas no son lineales, sino interconectadas (redes tróficas). Solo el <strong>10% de la energía</strong> pasa de un nivel trófico al siguiente (Regla del Diezmo Ecológico).</p>" +
                "<p><strong>3. Esquema en Pizarra del Caso Analizado:</strong><br>" +
                "<code>Pasto (Productor) → Ratón (Consumidor 1°) → Serpiente (Consumidor 2°) → Gavilán (Consumidor 3°)</code>.<br>" +
                "• Al retirar la serpiente, el ratón pierde su depredador natural y prolifera descontroladamente.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> En todo ecosistema cada organismo cumple un rol irremplazable; la alteración de un eslabón trófico desestabiliza toda la red ecológica.</p>");
    }

    private void construirCienciaCirculatorio(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Si colocamos la mano en el pecho sentimos latir el corazón unas 70 a 80 veces por minuto en reposo. ¿Por qué late sin detenerse y cómo llega el oxígeno desde los pulmones hasta la punta de los dedos?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Órganos del Sistema Circulatorio en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>El Corazón:</strong> Músculo hueco (miocardio) con 4 cavidades: 2 Aurículas (superiores) y 2 Ventrículos (inferiores). Funciona como bomba aspirante e impelente.</li>" +
                "<li><strong>Vasos Sanguíneos:</strong>" +
                "  * <em>Arterias:</em> Llevan sangre oxigenada desde el corazón a los tejidos (paredes gruesas y elásticas)." +
                "  * <em>Venas:</em> Conducen sangre desoxigenada con CO₂ de regreso al corazón (poseen válvulas)." +
                "  * <em>Capilares:</em> Vasos microscópicos donde se produce el intercambio de nutrientes y gases con las células.</li>" +
                "<li><strong>La Sangre:</strong> Glóbulos rojos (eritrocitos con hemoglobina que transportan O₂), Glóbulos blancos (leucocitos de defensa), Plaquetas (coagulación) y Plasma líquido.</li>" +
                "</ul>" +
                "<p><strong>2. Doble Circulación Humana:</strong> Circulación Menor/Pulmonar (Corazón ↔ Pulmones) y Circulación Mayor/Sistémica (Corazón ↔ Todo el cuerpo).</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La circulación sanguínea humana es doble, cerrada y completa (la sangre oxigenada nunca se mezcla con la desoxigenada en el corazón).</p>");
    }

    private void construirCienciaRespiratorio(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> ¿Por qué es fundamental respirar por la nariz y no por la boca, y en qué parte exacta de los pulmones el oxígeno pasa a la sangre?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Vías Respiratorias en Pizarra:</strong> Fosas nasales (filtran con cilios, calientan y humedecen el aire) → Faringe → Laringe (cuerdas vocales) → Tráquea (anillos cartilaginosos) → Bronquios → Bronquiolos → Alvéolos pulmonares.</p>" +
                "<p><strong>2. Los Pulmones y la Hematosis:</strong> En los millones de <strong>alvéolos pulmonares</strong> ocurre la <em>hematosis</em>: el oxígeno del aire pasa a la sangre y el dióxido de carbono de la sangre pasa a los alvéolos para ser exhalado.</p>" +
                "<p><strong>3. Mecánica Respiratoria:</strong></p>" +
                "<ul>" +
                "<li><strong>Inspiración:</strong> El diafragma se contrae y desciende, la caja torácica se expande y el aire ingresa.</li>" +
                "<li><strong>Espiración:</strong> El diafragma se relaja y asciende, la caja torácica disminuye y el aire es expulsado.</li>" +
                "</ul>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La respiración celular requiere el oxígeno captado por los pulmones para oxidar los nutrientes y producir la energía vital (ATP) del organismo.</p>");
    }

    private void construirCienciaCelula(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Si observamos una gota de agua estancada al microscopio vemos seres vivos diminutos formados por una sola célula. ¿Cuáles son las partes fundamentales de toda célula y en qué se diferencia una célula vegetal de una animal?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Teoría Celular y Estructura Básica en Pizarra:</strong> La célula es la unidad anatómica, funcional y genética de todos los seres vivos.</p>" +
                "<ul>" +
                "<li><strong>Membrana Plasmática:</strong> Barrera semipermeable que controla el ingreso y salida de sustancias.</li>" +
                "<li><strong>Citoplasma:</strong> Medio acuoso con citoesqueleto donde flotan los organelos celulares.</li>" +
                "<li><strong>Núcleo:</strong> Contiene el material genético (ADN) que dirige todas las actividades celulares.</li>" +
                "</ul>" +
                "<p><strong>2. Diferencias Clave Animal vs Vegetal en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Célula Vegetal: Posee <strong>Pared celular de celulosa</strong> (rigidez), <strong>Cloroplastos con clorofila</strong> (fotosíntesis) y una gran vacuola central.</li>" +
                "<li>Célula Animal: No tiene pared celular ni cloroplastos; posee centriolos para la división celular y vacuolas pequeñas.</li>" +
                "</ul>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Todos los seres vivos estamos constituidos por células; las células eucariotas poseen núcleo definido mientras que las procariotas (bacterias) tienen su ADN libre en el citoplasma.</p>");
    }

    private void construirCienciaEcosistemas(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática:</strong> En una laguna andina conviven peces, totorales, flamencos, agua fría, luz solar y rocas. ¿Cuáles son los componentes vivos y no vivos de este ecosistema y cómo se relacionan entre sí?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Componentes del Ecosistema en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Biotopo (Factores Abióticos):</strong> Componentes sin vida: luz solar, temperatura, agua, aire, suelo, altitud.</li>" +
                "<li><strong>Biocenosis (Factores Bióticos):</strong> Conjunto de seres vivos: plantas, animales, hongos, bacterias.</li>" +
                "</ul>" +
                "<p><strong>2. Relaciones Ecológicas:</strong> Mutualismo (+/+ cooperan, ej. abeja y flor), Parasitismo (+/- uno se beneficia perjudicando al otro, ej. garrapata y perro), Comensalismo (+/0, ej. pez rémora y tiburón) y Depredación.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El equilibrio ecológico depende de la interacción constante y armónica entre los factores bióticos y abióticos de su entorno.</p>");
    }

    private void construirCienciaMateria(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Pregunta Detonante:</strong> Al colocar cubos de hielo en un vaso con agua al sol, el hielo se derrite y luego el agua líquida desaparece con los días. ¿Cómo se llaman estos cambios de estado y por qué no cambia la sustancia química?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Estados de Agregación de la Materia en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Sólido:</strong> Forma y volumen definidos (fuerzas de atracción Fa &gt; fuerzas de repulsión Fr).</li>" +
                "<li><strong>Líquido:</strong> Volumen definido, forma variable del recipiente (Fa ≈ Fr).</li>" +
                "<li><strong>Gaseoso:</strong> Forma y volumen variables (Fr &gt;&gt; Fa). Alta compresibilidad.</li>" +
                "<li><strong>Plasma:</strong> Gas ionizado a altas temperaturas (estrellas, sol).</li>" +
                "</ul>" +
                "<p><strong>2. Cambios de Estado Físico en Pizarra:</strong></p>" +
                "<ul>" +
                "<li>Sólido → Líquido: <em>Fusión</em>. Líquido → Sólido: <em>Solidificación</em>.</li>" +
                "<li>Líquido → Gas: <em>Evaporación / Ebullición</em>. Gas → Líquido: <em>Condensación / Licuación</em>.</li>" +
                "<li>Sólido → Gas directo: <em>Sublimación directa</em>. Gas → Sólido directo: <em>Sublimación inversa / Deposición</em>.</li>" +
                "</ul>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> Los cambios de estado físico son fenómenos donde la materia cambia su ordenamiento molecular sin alterar su estructura química interna.</p>");
    }

    private void construirCienciaEnfermedadesSalud(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> En una época de lluvias, varios escolares se enferman de gripe y otros presentan fiebre alta tras ser picados por zancudos. ¿Cuál es la diferencia entre un virus y una bacteria, cómo se transmiten las enfermedades comunes y qué hábitos de prevención protegen a nuestra comunidad?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Conceptos Fundamentales de Salud y Enfermedad en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Definición de Salud (OMS):</strong> Estado de completo bienestar físico, mental y social, y no solo la ausencia de afecciones o enfermedades.</li>" +
                "<li><strong>Agentes Patógenos Causantes:</strong>" +
                "  <br>• <em>Bacterias:</em> Microorganismos unicelulares vivos (Cólera, tuberculosis TBC, salmonelosis, faringitis bacteriana). Se combaten con <strong>antibióticos</strong> recetados por un médico." +
                "  <br>• <em>Virus:</em> Partículas no celulares con material genético (Gripe, COVID-19, dengue, varicela, sarampión). <strong>No se curan con antibióticos</strong>; se previenen con vacunas." +
                "  <br>• <em>Hongos:</em> Pie de atleta, candidiasis. Se tratan con antimicóticos." +
                "  <br>• <em>Parásitos:</em> Amebas, oxiuros, tenias, piojos.</li>" +
                "<li><strong>Vías de Transmisión:</strong> Respiratoria (gotitas de saliva al toser), Digestiva (agua o alimentos contaminados), Vectorial (zancudo <em>Aedes aegypti</em> transmite el dengue) y Contacto directo.</li>" +
                "</ul>" +
                "<p><strong>2. Esquema de Prevención Activa en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Higiene Personal:</strong> Lavado correcto de manos con agua y jabón durante mínimo 20 segundos antes de comer y después de ir al baño.</li>" +
                "<li><strong>Vacunación Oportuna:</strong> Las vacunas entrenan al sistema inmunológico generando anticuerpos protectores de por vida.</li>" +
                "<li><strong>Consumo de Agua Segura:</strong> Hervir el agua o clorarla adecuadamente; lavar y desinfectar frutas y verduras.</li>" +
                "<li><strong>Control de Vectores:</strong> Lavar y tapar bien los tachos y recipientes de agua; eliminar llantas y objetos inservibles para evitar criaderos de zancudos.</li>" +
                "<li><strong>Nutrición Balanceada:</strong> Consumo de frutas ricas en vitamina C (cítricos, camu camu) para reforzar las defensas naturales.</li>" +
                "</ul>" +
                "<p><strong>3. Preguntas de Análisis y Fijación en Pizarra:</strong></p>" +
                "<p>• <em>Pregunta 1:</em> ¿Por qué no debemos automedicarnos con antibióticos ante un resfriado común?<br>" +
                "  <em>Respuesta fundamentada:</em> Porque el resfriado es causado por un virus, y los antibióticos solo destruyen bacterias. Tomar antibióticos sin necesidad genera resistencia bacteriana y daña la flora intestinal.<br>" +
                "• <em>Pregunta 2:</em> ¿Cuál es el vector transmisor del dengue y cómo se previene en casa?<br>" +
                "  <em>Respuesta:</em> El zancudo hembra <em>Aedes aegypti</em>. Se previene tapando depósitos de agua, eliminando agua estancada y limpiando floreros frecuentemente.</p>" +
                "<p><strong>4. Compromiso de Salud para el Cuaderno:</strong> Redactar un decálogo de 3 compromisos personales de higiene y prevención para el hogar y la escuela.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> La prevención mediante el lavado de manos, las vacunas y el saneamiento ambiental es la medida más económica y eficaz para evitar el contagio de enfermedades infecciosas.</p>");
    }

    private void construirCienciaProblemasAmbientales(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Los glaciares de la Cordillera Blanca en el Perú han perdido más del 50% de su superficie de hielo en los últimos 40 años, y en las ciudades el aire contiene humo y partículas nocivas. ¿Cuáles son las causas humanas de estos problemas ambientales y qué acciones concretas podemos realizar para conservar nuestro planeta?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Principales Problemas Ambientales Globales y Locales en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>Calentamiento Global y Efecto Invernadero Acentuado:</strong><br>" +
                "  • Emisión desmedida de Gases de Efecto Invernadero (GEI): Dióxido de carbono (CO₂ por quema de combustibles fósiles), Metano (CH₄) y Óxidos de nitrógeno (NOₓ).<br>" +
                "  • Consecuencias: Derretimiento de glaciares, elevación del nivel del mar, sequías prolongadas y fenómenos climáticos extremos.</li>" +
                "<li><strong>Contaminación del Aire, Agua y Suelo:</strong><br>" +
                "  • <em>Aire:</em> Smog vehicular, industrias, material particulado (PM 2.5) y lluvia ácida (SO₂ y NO₂).<br>" +
                "  • <em>Agua:</em> Vertido de aguas residuales sin tratar, plásticos de un solo uso en ríos y mares, relaves mineros.<br>" +
                "  • <em>Suelo:</em> Uso indiscriminado de pesticidas sintéticos y acumulación de basura a cielo abierto.</li>" +
                "<li><strong>Deforestación y Pérdida de Biodiversidad:</strong> Tala y quema indiscriminada de bosques amazónicos para agricultura no sostenible, destruyendo el hábitat de miles de especies.</li>" +
                "</ul>" +
                "<p><strong>2. Estrategias de Conservación y Mitigación en Pizarra:</strong></p>" +
                "<ul>" +
                "<li><strong>La Regla de las 3R Ecológicas:</strong><br>" +
                "  • <em>Reducir:</em> Disminuir el consumo de productos desechables y energía eléctrica innecesaria.<br>" +
                "  • <em>Reutilizar:</em> Dar un nuevo uso a envases, frascos y papeles antes de descartarlos.<br>" +
                "  • <em>Reciclar:</em> Separar residuos en tachos diferenciados (plástico, papel, vidrio, orgánico) para su transformación industrial.</li>" +
                "<li><strong>Áreas Naturales Protegidas (ANP en el Perú):</strong> Parques Nacionales (Manu, Huascarán), Reservas Nacionales (Paracas, Titicaca) que conservan la flora, fauna y fuentes de agua.</li>" +
                "<li><strong>Transición Energética:</strong> Fomentar el uso de energías limpias y renovables: energía solar, eólica e hidroeléctrica.</li>" +
                "</ul>" +
                "<p><strong>3. Preguntas de Indagación Científica en Pizarra:</strong></p>" +
                "<p>• <em>Pregunta 1:</em> ¿Cuál es la diferencia entre el efecto invernadero natural y el calentamiento global?<br>" +
                "  <em>Respuesta:</em> El efecto invernadero natural es beneficioso porque mantiene la temperatura promedio de la Tierra apta para la vida (15 °C); el calentamiento global es el aumento artificial y perjudicial de esa temperatura por exceso de CO₂ emitido por el hombre.<br>" +
                "• <em>Pregunta 2:</em> ¿Cómo ayuda el reciclaje a combatir la contaminación?<br>" +
                "  <em>Respuesta:</em> Disminuye la extracción de materias primas vírgenes (tala de árboles, petróleo), ahorra agua y energía en la industria, y reduce el volumen de basura en los botaderos.</p>" +
                "<p><strong>4. Actividad para el Cuaderno:</strong> Dibujar el ciclo de las 3R y plantear 2 acciones familiares de ahorro de agua y energía eléctrica.</p>");
        dto.setCierreDesc("<p><strong>Conclusiones:</strong> El cuidado del medio ambiente requiere conciencia ciudadana, desarrollo sostenible y el compromiso de cada estudiante para proteger los recursos naturales para las futuras generaciones.</p>");
    }

    private void construirCienciaGenerica(MomentosDTO dto, String tema, String grado, int parte, int total) {
        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Observación directa del entorno sobre <em>" + tema + "</em> (" + grado + "): ¿cómo se explica científicamente este fenómeno biológico o físico en los seres vivos y qué métodos de indagación permiten verificarlo?</p>");
        dto.setDesarrolloDesc("<p><strong>1. Fundamentos Científicos y Conceptos Clave de " + tema + ":</strong></p>" +
                "<ul>" +
                "<li>Principios biológicos y ecológicos que rigen la estructura y funcionamiento de los seres vivos.</li>" +
                "<li>Interacción de los organismos con los factores abióticos del entorno (agua, luz, suelo, aire).</li>" +
                "<li>Clasificación científica, niveles de organización y adaptaciones evolutivas.</li>" +
                "</ul>" +
                "<p><strong>2. Cuadro Comparativo y Esquema en Pizarra:</strong></p>" +
                "<table style='width:100%; border-collapse:collapse; margin-bottom:10px;' border='1'>" +
                "<tr style='background-color:#e8f4f8;'><th>Elemento de Análisis</th><th>Características Observadas</th><th>Importancia Biológica</th></tr>" +
                "<tr><td>Estructura Principal</td><td>Organización anatómica y celular específica</td><td>Permite el funcionamiento metabólico vital</td></tr>" +
                "<tr><td>Función Adaptativa</td><td>Respuesta a estímulos y homeostasis del medio</td><td>Asegura la supervivencia de la especie</td></tr>" +
                "</table>" +
                "<p><strong>3. Preguntas de Indagación Científica Resueltas en Pizarra:</strong></p>" +
                "<p>• <em>Pregunta 1:</em> ¿Qué papel cumple la relación de causa y efecto en el fenómeno estudiado?<br>" +
                "  <em>Respuesta fundamentada:</em> Toda variación ambiental genera una respuesta adaptativa medible en los seres vivos, comprobable mediante el método científico.<br>" +
                "• <em>Pregunta 2:</em> ¿Cómo influyen las actividades humanas sobre este proceso biológico?<br>" +
                "  <em>Respuesta fundamentada:</em> La conservación responsable y el equilibrio ecológico previenen la degradación de los ecosistemas.</p>" +
                "<p><strong>4. Ejercicios y Registro en Cuaderno:</strong> Dos preguntas reflexivas para consolidar el aprendizaje del día con esquemas gráficos rotulados.</p>");
        dto.setCierreDesc("<p><strong>Síntesis:</strong> El conocimiento científico de la naturaleza fomenta el pensamiento crítico y el respeto activo por la biodiversidad y el ambiente.</p>");
    }

    // =========================================================================
    // MOTOR UNIVERSAL INTELIGENTE DE RESPALDO
    // =========================================================================

    private void construirClaseUniversal(MomentosDTO dto, String tema, String subarea, String grado, int parte, int total) {
        String seguroTema = (tema != null && !tema.isBlank()) ? tema : "Tema Curricular";
        String subareaNorm = normalizar(subarea);

        dto.setInicioDesc("<p><strong>Situación Problemática en Pizarra:</strong> Planteamiento de un desafío central vinculado a <em>" + seguroTema + "</em> (" + subarea + " - " + grado + "): análisis de datos, formulación de hipótesis matemáticas/científicas y determinación del modelo de resolución adecuado.</p>");

        boolean esMatematica = subareaNorm.contains("matematica") || subareaNorm.contains("algebra") || subareaNorm.contains("aritmetica") ||
                subareaNorm.contains("geometria") || subareaNorm.contains("trigonometria") || subareaNorm.contains("fisica");

        if (esMatematica) {
            dto.setDesarrolloDesc("<p><strong>1. Marco Teórico y Ecuaciones Fundamentales de " + seguroTema + ":</strong></p>" +
                    "<ul>" +
                    "<li>Definición formal: Relación cuantitativa exacta entre las variables del problema.</li>" +
                    "<li>Fórmula general de resolución: <code>y = f(x)</code> ; transposición de términos y simplificación de expresiones.</li>" +
                    "<li>Propiedades operativas: Conservación de la igualdad, ley de signos y jerarquía de operadores.</li>" +
                    "</ul>" +
                    "<p><strong>2. Problema Modelo 1 (Resuelto en Pizarra paso a paso):</strong></p>" +
                    "<p><em>Enunciado:</em> Determinar el valor de la incógnita en la expresión: <code>4(x - 3) + 15 = 2(x + 7) + 5</code>.<br>" +
                    "<em>Solución paso a paso en pizarra:</em><br>" +
                    "• Paso 1 (Distributiva): 4x - 12 + 15 = 2x + 14 + 5.<br>" +
                    "• Paso 2 (Reducción): 4x + 3 = 2x + 19.<br>" +
                    "• Paso 3 (Transposición): 4x - 2x = 19 - 3  ⇒  2x = 16.<br>" +
                    "• Paso 4 (Despeje): x = 16 / 2 = <strong>8</strong>.<br>" +
                    "• Comprobación: 4(8 - 3) + 15 = 4(5) + 15 = 35 ; 2(8 + 7) + 5 = 2(15) + 5 = 35 (Igualdad verificada).<br>" +
                    "• <strong>Conjunto Solución: C.S. = {8}</strong>.</p>" +
                    "<p><strong>3. Problema Modelo 2 (Aplicación Cuantitativa Resuelta en Pizarra):</strong></p>" +
                    "<p><em>Enunciado:</em> En un problema de proporcionalidad y variación para <em>" + seguroTema + "</em>, se sabe que una cantidad inicial de 120 unidades se incrementa un 25% y posteriormente sufre una reducción de 15 unidades. Calcular el valor final obtenido.<br>" +
                    "• Incremento del 25%: 120 + (0.25 × 120) = 120 + 30 = 150 unidades.<br>" +
                    "• Reducción de 15 unidades: 150 - 15 = <strong>135 unidades finales</strong>.<br>" +
                    "• <strong>Resultado:</strong> El valor cuantitativo final es <strong>135</strong>.</p>" +
                    "<p><strong>4. Ejercicios Propuestos con Clave:</strong><br>" +
                    "1) Resolver 3(x + 4) = 2(x + 9). (Rpta: 3x + 12 = 2x + 18 ⇒ x = 6).<br>" +
                    "2) Calcular el 30% de 240 más el 20% de 150. (Rpta: 72 + 30 = 102).</p>");
        } else {
            dto.setDesarrolloDesc("<p><strong>1. Marco Conceptual y Fundamentos Científicos de " + seguroTema + ":</strong></p>" +
                    "<ul>" +
                    "<li>Definiciones disciplinares, clasificación taxonómica y principios rectores del fenómeno natural.</li>" +
                    "<li>Estructura anatómica, relaciones ecológicas o propiedades de la materia involucradas.</li>" +
                    "<li>Metodología de indagación: formulación de variables dependiente e independiente.</li>" +
                    "</ul>" +
                    "<p><strong>2. Esquema Científico de Pizarra:</strong></p>" +
                    "<ul>" +
                    "<li><em>Causa principal:</em> Factores biológicos y físicos determinantes del fenómeno.</li>" +
                    "<li><em>Efectos observados:</em> Evidencias medibles y transformaciones en los organismos o en el entorno.</li>" +
                    "<li><em>Medidas de aplicación y conservación:</em> Uso responsable de los recursos y hábitos saludables.</li>" +
                    "</ul>" +
                    "<p><strong>3. Preguntas de Aplicación e Indagación en Pizarra:</strong></p>" +
                    "<p>• <em>Pregunta 1:</em> ¿Cómo interactúan los componentes del sistema para mantener el equilibrio dinámico?<br>" +
                    "  <em>Respuesta fundamentada:</em> Mediante mecanismos de autorregulación y retroalimentación constante que responden a las variaciones del entorno.<br>" +
                    "• <em>Pregunta 2:</em> ¿Cuál es el impacto de la alteración de estos principios en la vida cotidiana?<br>" +
                    "  <em>Respuesta fundamentada:</em> Genera desequilibrios ecológicos o problemas de salud que requieren prevención y medidas correctivas inmediatas.</p>" +
                    "<p><strong>4. Tareas Dirigidas para el Cuaderno:</strong> Elaborar un organizador visual resumen y contestar dos preguntas reflexivas fundamentadas.</p>");
        }

        dto.setCierreDesc("<p><strong>Síntesis y Cierre:</strong> Consolidación de los aprendizajes centrales de <em>" + seguroTema + "</em>, conclusiones anotadas en la pizarra y registro ordenado en el cuaderno.</p>");
    }

    private String normalizar(String texto) {
        if (texto == null) return "";
        String s = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return s.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase(Locale.ROOT).trim();
    }
}
