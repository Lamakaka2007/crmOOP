package az.avtoservis.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Tapılmadı və ya başqa servisə aiddir. İkisini fərqləndirmirik ki, məlumat sızmasın. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {
}
