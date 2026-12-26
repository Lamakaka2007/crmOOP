package az.avtoservis.web;

import az.avtoservis.model.RuleException;
import az.avtoservis.service.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.Map;
import java.util.TreeMap;

/** Bütün səhifələr üçün ortaq: istifadəçi, demo işarəsi və xətaların göstərilməsi. */
@ControllerAdvice
public class GlobalAdvice {
    private final boolean demo;

    public GlobalAdvice(@Value("${app.demo:false}") boolean demo) {
        this.demo = demo;
    }

    @ModelAttribute("user")
    CurrentUser user(@AuthenticationPrincipal CurrentUser user) { return user; }

    @ModelAttribute("demo")
    boolean demo() { return demo; }

    @ModelAttribute("path")
    String path(HttpServletRequest request) { return request.getRequestURI(); }

    /** Qayda pozulubsa, istifadəçi əvvəlki səhifəyə qayıdır və səbəbi görür. */
    @ExceptionHandler(RuleException.class)
    String rule(RuleException e, HttpServletRequest request, RedirectAttributes redirect) {
        return back(e.getMessage(), request, redirect);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    String conflict(HttpServletRequest request, RedirectAttributes redirect) {
        return back("Məlumatı eyni anda başqası dəyişdi. Yenidən cəhd edin", request, redirect);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    String notSaved(DataIntegrityViolationException e, HttpServletRequest request, RedirectAttributes redirect) {
        if (e.getCause() instanceof ConstraintViolationException cause
                && cause.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
            return back("Bu məlumat artıq mövcuddur", request, redirect);
        }
        LoggerFactory.getLogger(GlobalAdvice.class).error("Data was not saved", e);
        return back("Məlumat saxlanmadı. Yenidən cəhd edin", request, redirect);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    String tooLarge(HttpServletRequest request, RedirectAttributes redirect) {
        return back("Şəkil çox böyükdür. Ən çox 15 MB", request, redirect);
    }

    private String back(String message, HttpServletRequest request, RedirectAttributes redirect) {
        Map<String, String> form = new TreeMap<>();
        if (request.getContentType() != null && request.getContentType().startsWith("application/x-www-form")) {
            request.getParameterMap().forEach((k, v) -> form.put(k, String.join(",", v)));
            form.remove("password");
            form.remove("_csrf");
        }
        redirect.addFlashAttribute("error", message);
        redirect.addFlashAttribute("form", form); // yazılanlar itməsin
        return "redirect:" + previousPath(request);
    }

    /** Referer-dən yalnız daxili yol götürülür, başqa sayta yönləndirmə mümkün deyil. */
    private static String previousPath(HttpServletRequest request) {
        try {
            URI uri = URI.create(request.getHeader("Referer"));
            String path = uri.getRawPath();
            boolean sameHost = request.getServerName().equalsIgnoreCase(uri.getHost());
            if (sameHost && path != null && path.startsWith("/") && !path.startsWith("//")) {
                return path + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery());
            }
        } catch (RuntimeException e) {
            // Referer yoxdur və ya pozulub
        }
        return "/";
    }
}
