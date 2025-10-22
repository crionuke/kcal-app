package app.starters.kcal.page.editRecord;

import app.starters.kcal.record.RecordService;
import app.starters.kcal.security.UserIdentity;
import app.starters.schema.kcal.record.UpdateRecord;
import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
@RequestScoped
@AllArgsConstructor
@Path("/kcal/edit-record")
public class EditRecordPage {

    final EditRecordService editRecordService;
    final RecordService recordService;
    final UserIdentity userIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance editRecord(EditRecordData data);
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@NotNull @QueryParam("id") final Long id) {
        final var record = recordService.getByIdAndCreatedByRequired(id, userIdentity.getUserId());

        final var data = new EditRecordData();
        data.recordId = record.getId();
        data.product = record.getProduct().getTitle();
        data.date = record.getDayDate();
        data.meal = record.getMealType();
        data.quantity = record.getQuantity();
        data.guest = userIdentity.isGuest();
        data.username = userIdentity.getUsername();

        return Templates.editRecord(data);
    }

    @POST
    @Path("/{id}/update")
    public Response update(@NotNull @PathParam("id") final Long id,
                          @Valid @BeanParam final EditRecordForm form) {
        final var userId = userIdentity.getUserId();

        final var updateRecord = new UpdateRecord();
        updateRecord.quantity = form.getQuantity();

        final var record = editRecordService.update(id, userId, updateRecord);
        return Response.seeOther(URI.create("/kcal/main-page?date=" + record.getDayDate())).build();
    }

    @POST
    @Path("/{id}/delete")
    public Response delete(@NotNull @PathParam("id") final Long id) {
        final var userId = userIdentity.getUserId();
        final var record = editRecordService.delete(id, userId);
        return Response.seeOther(URI.create("/kcal/main-page?date=" + record.getDayDate())).build();
    }
}
