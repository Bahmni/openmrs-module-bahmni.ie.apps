package org.bahmni.module.bahmni.ie.apps.controller;

import org.bahmni.module.bahmni.ie.apps.service.BahmniFormPrivilegesService;
import org.bahmni.module.bahmni.ie.apps.service.BahmniFormService;
import org.bahmni.module.bahmni.ie.apps.service.BahmniFormTranslationService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.openmrs.api.context.Context;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.Matchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.MockitoAnnotations.initMocks;

@RunWith(PowerMockRunner.class)
@PrepareForTest(Context.class)
@PowerMockIgnore("javax.management.*")
public class FormEndpointsAuthorizationTest {

    @Mock
    private BahmniFormService bahmniFormService;
    @Mock
    private BahmniFormTranslationService translationService;
    @Mock
    private BahmniFormPrivilegesService privilegesService;

    private BahmniFormController formController;
    private DownloadPdf downloadPdf;
    private JsonToPdfController jsonToPdfController;

    @Before
    public void setUp() {
        initMocks(this);
        // build the controllers first: loading their classes initialises logging, which must not see a mocked Context
        formController = new BahmniFormController(bahmniFormService, translationService, privilegesService);
        downloadPdf = new DownloadPdf();
        jsonToPdfController = new JsonToPdfController();
        PowerMockito.mockStatic(Context.class);
    }

    @Test
    public void shouldRefuseSavingFormPrivilegesWithoutASession() {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(false);

        ResponseEntity<?> response = formController.saveFormPrivileges(new ArrayList<>());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(privilegesService, never()).saveFormPrivileges(anyList());
    }

    @Test
    public void shouldRefuseSavingFormPrivilegesWithoutTheManageFormsPrivilege() {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(true);
        PowerMockito.when(Context.hasPrivilege(BahmniFormController.MANAGE_FORMS)).thenReturn(false);

        ResponseEntity<?> response = formController.saveFormPrivileges(new ArrayList<>());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(privilegesService, never()).saveFormPrivileges(anyList());
    }

    @Test
    public void shouldSaveFormPrivilegesWithTheManageFormsPrivilege() {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(true);
        PowerMockito.when(Context.hasPrivilege(BahmniFormController.MANAGE_FORMS)).thenReturn(true);

        ResponseEntity<?> response = formController.saveFormPrivileges(new ArrayList<>());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(privilegesService).saveFormPrivileges(anyList());
    }

    @Test
    public void shouldRefuseSavingTranslationsWithoutASession() {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(false);

        ResponseEntity<?> response = formController.FormTranslation(new ArrayList<>());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(translationService, never()).saveFormTranslation(anyList());
    }

    @Test
    public void shouldRefuseSavingTranslationsWithoutTheManageFormsPrivilege() {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(true);
        PowerMockito.when(Context.hasPrivilege(BahmniFormController.MANAGE_FORMS)).thenReturn(false);

        ResponseEntity<?> response = formController.FormTranslation(new ArrayList<>());

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(translationService, never()).saveFormTranslation(anyList());
    }

    @Test
    public void shouldSaveTranslationsWithTheManageFormsPrivilege() {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(true);
        PowerMockito.when(Context.hasPrivilege(BahmniFormController.MANAGE_FORMS)).thenReturn(true);

        ResponseEntity<?> response = formController.FormTranslation(new ArrayList<>());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(translationService).saveFormTranslation(anyList());
    }

    @Test
    public void shouldRefuseDownloadWithoutASession() throws Exception {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(false);

        ResponseEntity<byte[]> response = downloadPdf.download("form.pdf");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    @Test
    public void shouldRefuseJsonToPdfWithoutASession() throws Exception {
        PowerMockito.when(Context.isAuthenticated()).thenReturn(false);

        ResponseEntity<Map<String, String>> response = jsonToPdfController.convert("{}");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
}
