package com.example.resource;

import com.example.model.Producto;
import io.smallrye.mutiny.Uni;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @POST
    @WithTransaction
    public Uni<Producto> crear(Producto producto) {
        return Producto.persist(producto)
                .replaceWith(producto);
    }

    @GET
    public Uni<java.util.List<Producto>> listar() {
        return Producto.listAll();
    }

    // Nuevo: Eliminar producto por ID
    @DELETE
    @Path("/{id}")
    @WithTransaction
    public Uni<Response> eliminar(@PathParam("id") Long id) {
        return Producto.deleteById(id)
                .map(deleted -> deleted
                        ? Response.noContent().build()
                        : Response.status(Response.Status.NOT_FOUND).build()
                );
    }

    // Nuevo: Actualizar producto por ID
    @PUT
    @Path("/{id}")
    @WithTransaction
    public Uni<Response> actualizar(@PathParam("id") Long id, Producto datos) {
        return Producto.findById(id)
                .onItem().ifNotNull().transformToUni(producto -> {
                    Producto p = (Producto) producto;
                    p.nombre = datos.nombre;
                    p.descripcion = datos.descripcion;
                    p.precio = datos.precio;
                    return p.persist().replaceWith(Response.ok(p).build());
                })
                .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND).build());
    }
}
