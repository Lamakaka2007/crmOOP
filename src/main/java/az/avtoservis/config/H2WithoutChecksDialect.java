package az.avtoservis.config;

import org.hibernate.dialect.H2Dialect;

/**
 * H2-də CHECK məhdudiyyəti onu yaradan bağlantıdan asılı qalır: hovuz həmin bağlantını
 * (susmaya görə 30 dəqiqəyə) bağlayanda hər yazı "Check constraint invalid" xətası verir.
 * Ona görə H2-də CHECK yaratmırıq, icazəli dəyərləri enum-lar onsuz da qoruyur.
 */
public class H2WithoutChecksDialect extends H2Dialect {
    @Override
    public boolean supportsColumnCheck() { return false; }

    @Override
    public boolean supportsTableCheck() { return false; }
}
