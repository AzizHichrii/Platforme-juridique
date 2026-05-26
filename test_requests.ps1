# ===================================================================
# SCRIPT DE TEST REST API - PLATEFORME JURIDIQUE (SPRING BOOT)
# ===================================================================
# Ce script teste tous les endpoints du backend en simulant l'envoi
# des en-têtes d'authentification personnalisés.
# Assurez-vous que l'application Spring Boot est lancée (mvn spring-boot:run) sur le port 8080 !

$BaseUrl = "http://localhost:8080/api"

Write-Host "==================================================================" -ForegroundColor Cyan
Write-Host "DEBUT DES TESTS DE L'API REST" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan

# Helper function pour afficher les résultats proprement
function Print-Response($title, $response) {
    Write-Host ""
    Write-Host ">>> $title :" -ForegroundColor Green
    Write-Host ($response | ConvertTo-Json -Depth 5) -ForegroundColor Gray
    Write-Host "------------------------------------------------------------------" -ForegroundColor DarkGray
}

try {
    # ------------------------------------------------------------------
    # 1. AUTHENTIFICATION / INSCRIPTION
    # ------------------------------------------------------------------
    Write-Host "`n--- 1. INSCRIPTION ET CONNEXION ---" -ForegroundColor Yellow

    # Inscription d'un nouveau client
    $registerBody = @{
        email = "nouveau.client@gmail.com"
        password = "clientpassword"
        fullName = "Nouveau Client Test"
        phone = "+216 99 888 777"
        role = "CLIENT"
    } | ConvertTo-Json -Compress

    $regResponse = Invoke-RestMethod -Uri "$BaseUrl/auth/register" -Method Post -Body $registerBody -ContentType "application/json"
    Print-Response "1.1. Inscription d'un nouveau client (201 Created)" $regResponse

    # Connexion de l'avocate Maître Sophie Martin (ID: 2)
    $loginBody = @{
        email = "sophie.lawyer@juridique.com"
        password = "lawyer123"
    } | ConvertTo-Json -Compress

    $loginResponse = Invoke-RestMethod -Uri "$BaseUrl/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
    Print-Response "1.2. Connexion d'un Avocat existant (200 OK)" $loginResponse

    # ------------------------------------------------------------------
    # 2. ESPACE CLIENT
    # ------------------------------------------------------------------
    Write-Host "`n--- 2. ESPACE CLIENT (En-tête X-User-Role: CLIENT, X-User-Id: 4) ---" -ForegroundColor Yellow
    
    # Headers client (Jean Dupont - ID: 4)
    $clientHeaders = @{
        "X-User-Role" = "CLIENT"
        "X-User-Id" = "4"
    }

    # Recherche des avocats avec mot-clé "Affaires"
    $lawyersList = Invoke-RestMethod -Uri "$BaseUrl/client/lawyers?keyword=Affaires" -Method Get -Headers $clientHeaders
    Print-Response "2.1. Recherche des avocats par spécialité (Droit des Affaires)" $lawyersList

    # Consulter le profil complet de Sophie Martin (ID: 2)
    $sophieProfile = Invoke-RestMethod -Uri "$BaseUrl/client/lawyers/2" -Method Get -Headers $clientHeaders
    Print-Response "2.2. Profil détaillé de Maître Sophie Martin (avec ses Cas Résolus et Articles !)" $sophieProfile

    # Prise de rendez-vous avec Sophie Martin pour dans quelques jours
    $appointmentBody = @{
        lawyerId = 2
        appointmentDate = (Get-Date).AddDays(5).ToString("yyyy-MM-ddTHH:mm:ss")
        description = "Demande de conseil relecture contrat bail commercial"
    } | ConvertTo-Json -Compress

    $apptResponse = Invoke-RestMethod -Uri "$BaseUrl/client/appointments" -Method Post -Headers $clientHeaders -Body $appointmentBody -ContentType "application/json"
    Print-Response "2.3. Prise de rendez-vous client (201 Created)" $apptResponse

    # Liste des rendez-vous personnels du client
    $myAppts = Invoke-RestMethod -Uri "$BaseUrl/client/appointments" -Method Get -Headers $clientHeaders
    Print-Response "2.4. Liste des rendez-vous personnels du Client Jean" $myAppts

    # ------------------------------------------------------------------
    # 3. ESPACE AVOCAT
    # ------------------------------------------------------------------
    Write-Host "`n--- 3. ESPACE AVOCAT (En-tête X-User-Role: LAWYER, X-User-Id: 2) ---" -ForegroundColor Yellow

    # Headers avocat (Sophie Martin - ID: 2)
    $lawyerHeaders = @{
        "X-User-Role" = "LAWYER"
        "X-User-Id" = "2"
    }

    # Liste des rendez-vous reçus par l'avocate Sophie
    $lawyerAppts = Invoke-RestMethod -Uri "$BaseUrl/lawyer/appointments" -Method Get -Headers $lawyerHeaders
    Print-Response "3.1. Liste des rendez-vous reçus par Sophie" $lawyerAppts

    # Validation d'un rendez-vous (ex: ID du nouveau RDV ou le RDV 1 existant)
    $confirmRdv = Invoke-RestMethod -Uri "$BaseUrl/lawyer/appointments/1/status?status=CONFIRMED" -Method Put -Headers $lawyerHeaders
    Print-Response "3.2. Confirmation du rendez-vous 1 par l'avocate Sophie" $confirmRdv

    # Modèle prédictif de contrat - Test avec un contrat frauduleux !
    $fraudContractBody = @{
        contractTitle = "Contrat d'investissement Miracle"
        contractText = "Nous offrons un rendement garanti de 20% par mois, garanti 100% sans risque. Transférez immédiatement l'intégralité de vos capitaux sur notre compte offshore situé à l'étranger. Aucune responsabilité en cas de perte."
    } | ConvertTo-Json -Compress

    $fraudAnalysis = Invoke-RestMethod -Uri "$BaseUrl/lawyer/contracts/predict" -Method Post -Headers $lawyerHeaders -Body $fraudContractBody -ContentType "application/json"
    Print-Response "3.3. Analyse d'un contrat suspect par le MOTEUR PREDICTIF (Détection Fraude)" $fraudAnalysis

    # Récupérer l'historique d'analyses faites par l'avocate Sophie
    $history = Invoke-RestMethod -Uri "$BaseUrl/lawyer/contracts/history" -Method Get -Headers $lawyerHeaders
    Print-Response "3.4. Historique complet des prédictions de contrat faites par Sophie" $history

    # ------------------------------------------------------------------
    # 4. ESPACE ADMINISTRATEUR
    # ------------------------------------------------------------------
    Write-Host "`n--- 4. ESPACE ADMINISTRATEUR (En-tête X-User-Role: ADMIN, X-User-Id: 1) ---" -ForegroundColor Yellow

    $adminHeaders = @{
        "X-User-Role" = "ADMIN"
        "X-User-Id" = "1"
    }

    # Statistiques du tableau de bord
    $adminStats = Invoke-RestMethod -Uri "$BaseUrl/admin/stats" -Method Get -Headers $adminHeaders
    Print-Response "4.1. Tableau de bord des statistiques de l'Admin" $adminStats

    # Modification du compte client Jean (CRUD - Update)
    $updateBody = @{
        fullName = "Jean Dupont Modifie par Admin"
        phone = "+216 99 999 999"
    } | ConvertTo-Json -Compress

    $updatedUser = Invoke-RestMethod -Uri "$BaseUrl/admin/users/4" -Method Put -Headers $adminHeaders -Body $updateBody -ContentType "application/json"
    Print-Response "4.2. Modification du compte de Jean par l'Admin (CRUD - Update)" $updatedUser

    # ------------------------------------------------------------------
    # 5. VERIFICATION DU CONTROLE DE SECURITE INTERCEPTOR (403 Forbidden)
    # ------------------------------------------------------------------
    Write-Host "`n--- 5. TEST DU CONTROLE DE SECURITE (AuthInterceptor) ---" -ForegroundColor Yellow
    Write-Host "Tentative de lire le tableau de bord Admin avec un rôle CLIENT..." -ForegroundColor DarkYellow
    
    try {
        Invoke-RestMethod -Uri "$BaseUrl/admin/stats" -Method Get -Headers $clientHeaders
    } catch {
        $ex = $_.Exception.Response
        $reader = New-Object System.IO.StreamReader($ex.GetResponseStream())
        $errBody = $reader.ReadToEnd()
        Write-Host "Code de statut intercepté : $($ex.StatusCode)" -ForegroundColor Red
        Write-Host "Corps de l'erreur intercepté : $errBody" -ForegroundColor Red
    }

} catch {
    Write-Error "Une erreur est survenue lors de l'exécution des requêtes de test : $_"
}

Write-Host "`n==================================================================" -ForegroundColor Cyan
Write-Host "FIN DES TESTS" -ForegroundColor Cyan
Write-Host "==================================================================" -ForegroundColor Cyan
