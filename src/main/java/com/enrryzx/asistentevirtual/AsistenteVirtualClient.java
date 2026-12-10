package com.enrryzx.asistentevirtual;

import com.enrryzx.asistentevirtual.destino.LocalizadorService;
import com.enrryzx.asistentevirtual.ui.DestinoHud;
import net.fabricmc.api.ClientModInitializer;

public class AsistenteVirtualClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        LocalizadorService.iniciar();
        DestinoHud.registrar();
    }
}
