package com.concur_expense_connect.resources;

import com.concur_expense_connect.representations.FileChange;
import com.yammer.metrics.annotation.Timed;
import org.apache.log4j.Logger;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/drive-notification")
@Produces(value = MediaType.APPLICATION_JSON)
@Consumes(value = MediaType.APPLICATION_JSON)
public class NotificationResource {

    static Logger log = Logger.getLogger(NotificationResource.class.getName());

    @POST
    @Timed
    public Response index(@Valid FileChange change) {
        log.info("change notification received: " + change.toString());
        return Response.ok().build();
    }
}
