package ma.glsid.ap6.aspect;

/** La révision change lorsque les données utilisées par un calcul sont modifiées. */
public interface Versioned {
    long getRevision();
}
