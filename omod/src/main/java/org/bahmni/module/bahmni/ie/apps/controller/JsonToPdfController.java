/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at https://www.bahmni.org/license/mplv2hd.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */

package org.bahmni.module.bahmni.ie.apps.controller;

import com.lowagie.text.DocumentException;
import org.apache.log4j.Logger;
import org.bahmni.module.bahmni.ie.apps.util.json.impl.ParserImpl;
import org.bahmni.module.bahmni.ie.apps.util.pdf.impl.BahmniPDFFormImpl;
import org.json.JSONObject;
import org.openmrs.api.context.Context;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.v1_0.controller.BaseRestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Controller
public class JsonToPdfController extends BaseRestController {
    private final String baseUrl = "/rest/" + RestConstants.VERSION_1 + "/bahmniie/form";
    private Logger logger = Logger.getLogger(JsonToPdfController.class);

    @Autowired
    ParserImpl parser;

    @RequestMapping(value = baseUrl + "/jsonToPdf", method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<Map<String, String>> convert(@RequestBody String string) {
        if (!Context.isAuthenticated()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        try {
            JSONObject jsonFile = new JSONObject(string);
            BahmniPDFFormImpl bahmniPDFForm = new BahmniPDFFormImpl();
            String generatedPdfDirPath = new String("/home/bahmni/pdf/");
            String gerneratedPdfName = parser.jsonToPdfParser(bahmniPDFForm, jsonFile).substring(generatedPdfDirPath.length());
            Map<String, String> response = new HashMap<>();
            response.put("pdfName", gerneratedPdfName);
            return ResponseEntity.ok(response);
        } catch (IOException | DocumentException e) {
            logger.error("PDF generation request failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Collections.singletonMap("error", "PDF generation failed"));
        }
    }
}
