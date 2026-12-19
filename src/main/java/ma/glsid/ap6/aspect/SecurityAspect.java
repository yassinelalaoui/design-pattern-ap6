package ma.glsid.ap6.aspect;

import ma.glsid.ap6.security.SecurityContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("ma.glsid.ap6.aspect.SecurityAspect, ma.glsid.ap6.aspect.LoggingAspect, ma.glsid.ap6.aspect.CacheAspect, *")
public class SecurityAspect {
    @Around(value = "execution(@ma.glsid.ap6.aspect.SecuredBy * *(..)) && @annotation(rule)", argNames = "point,rule")
    public Object authorize(ProceedingJoinPoint point, SecuredBy rule) throws Throwable {
        SecurityContext.requireAnyRole(rule.roles());
        return point.proceed();
    }
}
