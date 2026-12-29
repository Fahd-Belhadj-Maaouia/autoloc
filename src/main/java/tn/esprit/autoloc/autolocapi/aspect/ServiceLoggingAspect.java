package tn.esprit.autoloc.autolocapi.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect AOP appliqué à toutes les méthodes des classes de service.
 *
 * Pointcut ciblé :
 *   tn.esprit.autoloc.autolocapi.service.*Impl.*(..)
 *   (toutes les méthodes de toutes les classes *Impl dans le package service)
 *
 * Advices implémentés :
 *   @Before   – log de l'appel entrant (nom méthode + arguments)
 *   @After    – log de la fin d'exécution (qu'elle réussisse ou lève une exception)
 *   @AfterReturning – log de la valeur retournée
 *   @AfterThrowing  – log de l'exception levée
 *   @Around   – mesure du temps d'exécution
 */
@Slf4j
@Aspect
@Component
public class ServiceLoggingAspect {

    // =========================================================================
    // Pointcut — toutes les méthodes de toutes les classes *Impl du package service
    // =========================================================================
    @Pointcut("execution(* tn.esprit.autoloc.autolocapi.service.*Impl.*(..))")
    public void serviceMethodes() { }

    // =========================================================================
    // @Before — avant chaque appel de méthode service
    // =========================================================================
    @Before("serviceMethodes()")
    public void logAvantAppel(JoinPoint jp) {
        String classe = jp.getTarget().getClass().getSimpleName();
        String methode = jp.getSignature().getName();
        Object[] args  = jp.getArgs();
        log.info("[AOP @Before] ▶ {}.{}() — arguments : {}",
                classe, methode, Arrays.toString(args));
    }

    // =========================================================================
    // @After — après chaque méthode (toujours exécuté)
    // =========================================================================
    @After("serviceMethodes()")
    public void logApresAppel(JoinPoint jp) {
        String classe  = jp.getTarget().getClass().getSimpleName();
        String methode = jp.getSignature().getName();
        log.info("[AOP @After] ✔ {}.{}() — exécution terminée.",
                classe, methode);
    }

    // =========================================================================
    // @AfterReturning — après un retour normal, log de la valeur retournée
    // =========================================================================
    @AfterReturning(pointcut = "serviceMethodes()", returning = "resultat")
    public void logRetour(JoinPoint jp, Object resultat) {
        String classe  = jp.getTarget().getClass().getSimpleName();
        String methode = jp.getSignature().getName();
        log.info("[AOP @AfterReturning] ✅ {}.{}() — valeur retournée : {}",
                classe, methode,
                resultat == null ? "void / null" : resultat);
    }

    // =========================================================================
    // @AfterThrowing — si la méthode lève une exception
    // =========================================================================
    @AfterThrowing(pointcut = "serviceMethodes()", throwing = "ex")
    public void logException(JoinPoint jp, Throwable ex) {
        String classe  = jp.getTarget().getClass().getSimpleName();
        String methode = jp.getSignature().getName();
        log.error("[AOP @AfterThrowing] ❌ {}.{}() — exception : {} — message : {}",
                classe, methode,
                ex.getClass().getSimpleName(),
                ex.getMessage());
    }

    // =========================================================================
    // @Around — mesure le temps d'exécution de chaque méthode service
    // =========================================================================
    @Around("serviceMethodes()")
    public Object mesurerTemps(ProceedingJoinPoint pjp) throws Throwable {
        String classe  = pjp.getTarget().getClass().getSimpleName();
        String methode = pjp.getSignature().getName();

        long debut = System.currentTimeMillis();
        log.info("[AOP @Around] ⏱ Début de {}.{}()", classe, methode);

        try {
            Object resultat = pjp.proceed();
            long duree = System.currentTimeMillis() - debut;
            log.info("[AOP @Around] ⏱ Fin de {}.{}() — durée : {} ms", classe, methode, duree);
            return resultat;
        } catch (Throwable ex) {
            long duree = System.currentTimeMillis() - debut;
            log.error("[AOP @Around] ⏱ {}.{}() — exception après {} ms : {}",
                    classe, methode, duree, ex.getMessage());
            throw ex;
        }
    }
}
