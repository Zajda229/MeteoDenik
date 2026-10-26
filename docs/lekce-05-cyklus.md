# Cvičení 5.1 – Životní cyklus Activity

## Tabulka experimentů

| Scénář | Očekávané callbacky             | Skutečné callbacky (Logcat) | Vysvětlení rozdílu |
|---|---------------------------------|---|---|
| **1. Spuštění aplikace z ikony** | `onCreate → onStart → onResume` | `onCreate (savedInstanceState = false) → onStart → onResume` | Výsledek odpovídá očekávání. Android vytvořil novou instanci aktivity. Hodnota `savedInstanceState = false` znamená, že při vytvoření aktivity nebyl předán uložený stav. |
| **2. Rotace displeje** | `onPause → onStart → onResume`  | `onPause → onStop → onDestroy (isFinishing = false) → onCreate (savedInstanceState = true) → onStart → onResume` | Výsledek odpovídá očekávání. Při změně orientace displeje Android zničil původní instanci aktivity a vytvořil novou. `isFinishing = false` potvrzuje, že nešlo o běžné ukončení aktivity. Nová instance obdržela uložený stav. |
| **3. Stisknutí Home** | `onPause → onStop`              | `onPause → onStop` | Výsledek odpovídá očekávání. Aktivita přešla na pozadí, ale nebyla zničena. Její instance zůstala zachována. |
| **4. Návrat do aplikace** | `onStart → onResume`            | `onRestart → onStart → onResume` | Výsledek odpovídá očekávání. Android obnovil existující instanci aktivity. Proto nebylo nutné znovu volat `onCreate`. |
| **5. Stisknutí Zpět na MainActivity** | `onPause → onStop`              | `onPause → onStop` | Výsledek se liší od očekávání. Aktivita nebyla zničena, ale pouze přešla na pozadí. Toto chování může souviset s novějším způsobem zpracování systémové navigace Zpět, kdy se kořenová aktivita přesune na pozadí místo jejího ukončení. |
| **6. Ukončení procesu na pozadí a návrat** | `onStop → onDestroy`            | `PROCESS ENDED (6560)` | Logcat potvrzuje ukončení procesu aplikace. Není zaznamenáno volání `onDestroy`, což odpovídá možnosti ukončení procesu bez callbacku aktivity. Výpis však neobsahuje následný návrat do aplikace, takže nelze ověřit, zda Android obnovil aktivitu a její uložený stav. |
