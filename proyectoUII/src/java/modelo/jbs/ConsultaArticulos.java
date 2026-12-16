package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Named("oConsArticulos")
@RequestScoped
public class ConsultaArticulos implements Serializable{
    private static final int TAMANIO_PAGINA = 5;
    private Articulo[] articulos;
    private String filtro = "";
    private int pagina = 0;

    private List<Articulo> getFiltrados() {
        Articulo oArticulo = new Articulo();
        if (articulos == null) {
            try{
                articulos = oArticulo.buscarTodos();
            } catch(Exception e){
                throw new IllegalStateException("No fue posible consultar el catálogo", e);
            }
        }
        if (articulos == null) return Collections.emptyList();
        String termino = filtro == null ? "" : filtro.strip().toLowerCase(Locale.ROOT);
        return Arrays.stream(articulos)
                .filter(a -> termino.isEmpty() || contiene(a.getClave(), termino)
                        || contiene(a.getNombre(), termino) || contiene(a.getMarca(), termino)
                        || contiene(a.getTipo(), termino))
                .collect(Collectors.toList());
    }

    private boolean contiene(String valor, String termino) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(termino);
    }

    public List<Articulo> getLista() {
        List<Articulo> filtrados = getFiltrados();
        int totalPaginas = Math.max(1, (int) Math.ceil((double) filtrados.size() / TAMANIO_PAGINA));
        pagina = Math.min(Math.max(0, pagina), totalPaginas - 1);
        int desde = pagina * TAMANIO_PAGINA;
        return filtrados.subList(desde, Math.min(desde + TAMANIO_PAGINA, filtrados.size()));
    }

    public String filtrar() { pagina = 0; return null; }
    public String anterior() { if (pagina > 0) pagina--; return null; }
    public String siguiente() { if (pagina + 1 < getTotalPaginas()) pagina++; return null; }
    public boolean isPrimeraPagina() { return pagina == 0; }
    public boolean isUltimaPagina() { return pagina + 1 >= getTotalPaginas(); }
    public int getPaginaMostrada() { return pagina + 1; }
    public int getTotalPaginas() { return Math.max(1, (int) Math.ceil((double) getFiltrados().size() / TAMANIO_PAGINA)); }
    public int getTotalResultados() { return getFiltrados().size(); }
    public String getFiltro() { return filtro; }
    public void setFiltro(String filtro) { this.filtro = filtro; }
}
