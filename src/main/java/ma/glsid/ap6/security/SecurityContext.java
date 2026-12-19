package ma.glsid.ap6.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Comptes locaux réservés à la démonstration. La session appartient au thread courant. */
public final class SecurityContext {
    private static final Map<String, Account> ACCOUNTS;
    private static final ThreadLocal<Account> CURRENT = new ThreadLocal<>();

    static {
        Map<String, Account> accounts = new HashMap<>();
        accounts.put("admin", new Account("admin123", "ADMIN", "USER"));
        accounts.put("analyst", new Account("analyst123", "USER"));
        ACCOUNTS = Collections.unmodifiableMap(accounts);
    }

    private SecurityContext() { }

    public static void login(String username, String password) {
        CURRENT.remove();
        Account account = ACCOUNTS.get(username);
        if (account == null || password == null || !MessageDigest.isEqual(
                account.password.getBytes(StandardCharsets.UTF_8), password.getBytes(StandardCharsets.UTF_8))) {
            throw new SecurityException("Identifiants invalides");
        }
        CURRENT.set(account);
    }

    public static void logout() { CURRENT.remove(); }

    public static void requireAnyRole(String[] roles) {
        Account account = CURRENT.get();
        if (account == null) throw new SecurityException("Authentification requise");
        for (String role : roles) {
            if (account.roles.contains(role)) return;
        }
        throw new SecurityException("Rôle insuffisant");
    }

    private static final class Account {
        final String password;
        final Set<String> roles;
        Account(String password, String... roles) {
            this.password = password;
            this.roles = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(roles)));
        }
    }
}
