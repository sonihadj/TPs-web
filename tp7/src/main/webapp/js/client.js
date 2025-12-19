/**
 * Fonction spécifiques au métier de l'application.
 * À compléter en vous inspirant de ce qui est déjà fait.
 * La partie ("region") Modèle fait des transformations de données entre les objets de l'application et les contenus des requêtes/réponses.
 * La region Requêtes asynchrones envoie les requêtes au serveur et traite les réponses.
 * @Author Lionel Médini
 */

//#region Modèle
/**
 * Génère un objet correspondant à une requête de création de réservation.
 * @returns {{courtId, creatorId, startTime: string, endTime: string}} Correspond à un ReservationRequestDto côté serveur
 */
function getReservationRequestDto() {
    // Formatage des dates à partir des données du formulaire
    let start = new Date(document.getElementById("startDate").value);
    start.setHours(Number(document.getElementById("startTime").value.split(":")[0]));
    start.setMinutes(Number(document.getElementById("startTime").value.split(":")[1]));
    const end = new Date(
        start.setMilliseconds(
            start.getMilliseconds() + Number(document.getElementById("duration").value) * 60000
        )
    );

    return {
        courtId: document.getElementById("courtId").value,
        creatorId: localUser.login,
        startTime: start.toISOString(),
        endTime: end.toISOString()
    };
}

/**
 * Renvoie le résumé d'une réservation prêt à être templaté dans les vues de type liste
 * @param reservationResponse Le résultat de la promesse "response.json()" après récupération d'une réservation
 * @param resaId L'ID de la réservation (qui n'est pas dans le JSON de la réponse)
 * @returns {{resaId: *, courtId: *, ownerId, startDate: *, startTime}} Le résumé de la réservation
 */
function getReservationResume(reservationResponse, resaId) {
    return {
        resaId: resaId.replace("reservations/", "reservation/"),
        courtId: reservationResponse.courtId,
        ownerId: reservationResponse.ownerId,
        startDate: getFormattedDate(new Date(reservationResponse.startTime)),
        startTime: getFormattedTime(new Date(reservationResponse.startTime)),
        endDate: getFormattedDate(new Date(reservationResponse.endTime)),
        endTime: getFormattedTime(new Date(reservationResponse.endTime)),
        players: reservationResponse.players,
        comments: reservationResponse.comments
    };
}
//#endregion Modèle

//#region Requêtes asynchrones
/**
 * Fonction à réaliser pour récupérer les données des listes de réservations que l'utilisateur connecté organise ou auxquelles il est inscrit.
 */
function loadIndex() {
    if(!localUser || !localUser.login){
        console.error("Utilisateur non connecté ou non défini");
        return;
    }
    document.getElementById("indexName").innerText = localUser.name;
    document.getElementById("userName").innerText = localUser.name;
    let organizedCount = 0;
    let subscribedCount = 0;

    sendRequest(`/users/${localUser.login}/ownedReservations`, "GET")
        .then((response) => response.ok ? response.json() : Promise.reject("Erreur lors de la récupération des réservations."))
        .then((data) => {
            if (Array.isArray(data.ownedReservations)) {
                organizedCount = data.ownedReservations.length;
            }
            document.getElementById("indexOwned").innerText = organizedCount;
        })
        .catch((err) => console.error("Erreur dans loadIndex : " + err));

    sendRequest(`/users/${localUser.login}/registeredReservations`, "GET")
        .then((response) => response.ok ? response.json() : Promise.reject("Erreur lors de la récupération des réservations inscrites."))
        .then((data) => {
            if (Array.isArray(data.registeredReservations)) {
                subscribedCount = data.registeredReservations.length;
            }
            document.getElementById("indexRegistered").innerText = subscribedCount;
        })
        .catch((err) => console.error("Erreur dans loadIndex (inscrites) : " + err));
}

/**
 * Met à jour le nombre d'utilisateurs de l'API sur la vue "index".
 */
function loadUserCount() {
    sendRequest("/users", "GET", null, false)
        .then((response) => {
            if(response.ok && response.headers.get("Content-Type").includes("application/json")) {
                return response.json();
            } else {
                throw new Error("Response is error (" + response.status + ") or does not contain JSON (" + response.headers.get("Content-Type") + ").");
            }
        })
        .then((json) => {
            if(Array.isArray(json.users)) {
                document.getElementById("nbUsers").innerText = json.users.length;
            } else {
                throw new Error(json.users + " is not an array.");
            }
        })
        .catch((err) => {
            console.error("In loadUserCount: " + err);
        });
}


/**
 * Charge la liste de réservations et template la vue "reservationList" avec cette liste.
 */
function loadReservationList() {
    sendRequest("/reservations", "GET")
        .then((response) => {
            if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                response.json().then((responseBody) => {
                    Promise.all(
                        responseBody.reservations.map((reservationLink) => {
                            return sendRequest("/" + reservationLink.link, "GET")
                                .then((resp) => {
                                    if (resp.ok || resp.status === 304) {
                                        return resp.json().then((reservation) => {
                                            const isRegistered = reservation.players.some(
                                                (player) => player.link === `users/${localUser.login}`
                                            );
                                            return {
                                                ...getReservationResume(reservation, reservationLink.link),
                                                isRegistered: isRegistered
                                            };
                                        });
                                    }
                                })
                                .catch((err) => {
                                    console.error("In loadReservationList: " + err);
                                });
                        })
                    )
                    .then((reservationResumes) => {
                        // console.log("In loadReservationList:", reservationResumes);
                        reservationResumes.forEach(reservation => {
                                reservation.isOwner = reservation.ownerId === localUser.login;
                            });
                        templateReservations({resumes: reservationResumes});
                    });
                });
            } else {
                throw new Error("Bad response code (" + response.status + ").");
            }
        })
        .catch((err) => {
            displayRequestResult("Erreur de récupération de la liste de réservations.", "alert-danger");
            console.error("In loadReservationList: " + err);
        });
}

/**
 * Charge une réservation et template la vue "reservation" avec cette réservation.
 * @param resaId L'ID de la réservation à templater
 */
function loadReservation(resaId) {
    sendRequest(`/reservations/${resaId}`, "GET")
        .then((response) => {
            if (response.ok && response.headers.get("Content-Type").includes("application/json")) {
                response.json().then((reservation) => {
                    // console.log("In loadReservation:", reservation);
                    if(localUser.login === reservation.ownerId){
                        templateOwnerReservations(reservation);
                    } else {
                        templateReservation(reservation);
                    }
                });
            } else {
                throw new Error(`Bad response code (${response.status}).`);
            }
        })
        .catch((err) => {
            displayRequestResult(`Erreur de récupération de la réservation ${resaId}`, "alert-danger");
            console.error("In loadReservation: " + err);
        });
}

/**
 * Crée une nouvelle réservation à partir des données dans le formulaire de la page.
 */
function createReservation() {
    // Récupération des données correctement formatées
    const body = getReservationRequestDto();
    // console.log("In createReservation:", body);

    // Envoi de la requête
    sendRequest("/reservations", "POST", body)
        .then((response) => {
            if(response.status === 201 && response.headers.get("Location").includes("reservations/")) {
                const resaId = response.headers.get("Location").split("reservations/")[1];
                token = response.headers.get("Authorization").substring(7);
                console.log("Authorization dans createReservation:  " + token);
                displayRequestResult("Réservation créée", "alert-success");
            } else {
                throw new Error(`Bad response code (${response.status}) ou header manquant.`);
            }
        })
        .catch((err) => {
           if (err.response && err.response.text) {
                   err.response.text().then((text) => {
                       displayRequestResult("Création de la réservation refusée ou impossible: " + text, "alert-danger");
                   });
               } else {
                   displayRequestResult("Création de la réservation refusée ou impossible", "alert-danger");
               }
               console.error("In createReservation: " + err);
        })
}

/**
 * Envoie la requête de login en fonction du contenu des champs de l'interface.
 */
function connect() {
    const body = {
        login: document.getElementById("login_input").value,
        name: document.getElementById("name_input").value
    };
    sendRequest("/users/login", "POST", body)
        .then((response) => {
            if(response.status === 204) {
                displayRequestResult("Connexion réussie", "alert-success");
                token = response.headers.get("Authorization").substring(7);
                console.log("In login: Authorization = " + token);
                location.hash = "#index";
                displayConnected(true);
                localUser = body;

                sendRequest("/users/" + body.login, "GET")
                    .then((resp) => resp.json())
                    .then((user) => { localUser = user;
                        // console.log("Login\nlocalUser :" + JSON.stringify(localUser));
                    });

            } else {
                throw new Error(`Bad response code (${response.status}).`);
            }
        })
        .catch((err) => {
            displayRequestResult("Connexion refusée ou impossible", "alert-danger");
            console.error("In login: " + err);
        });
}

/**
 * Réalise la déconnexion.
 */
function deco() {
    sendRequest("/users/logout", "POST")
        .then((response) => {
            if(response.status === 204) {
                displayRequestResult("Déconnexion réussie", "alert-success");
                token = null;
                delete localUser;
                // console.log("Logout\nlocalUser :" + JSON.stringify(localUser));
                location.hash = "#index";
            } else {
                throw new Error(`Bad response code (${response.status}).`);
            }
        })
        .catch((err) => {
            displayRequestResult("Déconnexion refusée ou impossible", "alert-danger");
            console.error("In logout: " + err);
        });

    location.hash = "#index";
    displayConnected(false);
}

/**
 * Convenience function qui génère et envoie la requête de la "bonne" façon pour l'application.
 * @param path Le chemin sur le serveur à partir de l'URL de base
 * @param method La méthode HTTP
 * @param body Un objet JS sérialisable en JSON ou null
 * @param auth Un booléen qui indique si un token doit être envoyé (si utilisateur connecté)
 * @returns {Promise<Response>} La promesse renvoyée par fetch après l'envoi de la requête
 */
function sendRequest(path, method, body = null, auth = true) {
    let requestConfig = {
        method: method,
        headers: new Headers(),
        mode: "cors" // pour le cas où vous utilisez un serveur différent pour l'API et le client.
    };

    if(body != null) {
        requestConfig.headers.append("Content-Type", "application/json");
        requestConfig.body = JSON.stringify(body);
    } else {
        requestConfig.headers.append("Accept", "application/json");
    }
    if(auth && token != null) {
        requestConfig.headers.append("Authorization", "Bearer " + token);
    }
    console.log("le token pour l'envoi est: " + token);
    return fetch(baseUrl + path, requestConfig);
}

/**
 * Mise à jour de la page d'accueil : recharger le nombre d'utilisateurs.
 */
setInterval(loadUserCount, 5000);
//#endregion Requêtes asynchrones


// =============================
// AJOUT DE FONCTIONS RESTANTES
// =============================

// Fonction pour récupérer les détails d'une réservation
async function fetchReservationDetails(reservationLink) {
    try {
        // <= Manquaient les backticks
        const response = await sendRequest(`/` + reservationLink, "GET");
        if (response.ok) {
            return response.json();
        } else {
            console.error(`Erreur lors de la récupération de la réservation : ${reservationLink}`);
            return null;
        }
    } catch (err) {
        console.error("Erreur réseau pour récupérer une réservation :", err);
        return null;
    }
}

// NOTE : Ce "loadUser" asynchrone va écraser le "loadUser" synchro défini plus haut
//        Considère renommer cette fonction si tu veux les deux en parallèle.
async function loadUser(login) {
    try {
        // Récupération des données utilisateur et des réservations où il est inscrit
        const [userResponse, registeredReservationsResponse] = await Promise.all([
            sendRequest(`/users/${login}`, "GET"),
            sendRequest(`/users/${login}/registeredReservations`, "GET"),
        ]);

        if (!userResponse.ok || !registeredReservationsResponse.ok) {
            throw new Error("Erreur dans la récupération des données utilisateur ou des réservations.");
        }

        const userData = await userResponse.json();
        const registeredReservationsLinks = await registeredReservationsResponse.json();

        // Requêtes pour récupérer les détails des réservations
        const ownedReservationsDetails = await Promise.all(
            userData.ownedReservations.map((resa) => fetchReservationDetails(resa.link))
        );

        const registeredReservationsDetails = await Promise.all(
            registeredReservationsLinks.registeredReservations.map((resa) => fetchReservationDetails(resa.link))
        );

        // Formater les réservations en utilisant getReservationResume
        const ownedReservationsFormatted = ownedReservationsDetails
            .filter((resa) => resa !== null)
            .map((resa, index) => getReservationResume(resa, userData.ownedReservations[index].link));

        const registeredReservationsFormatted = registeredReservationsDetails
            .filter((resa) => resa !== null)
            .map((resa, index) =>
                getReservationResume(resa, registeredReservationsLinks.registeredReservations[index].link)
            );

        // Ajouter les réservations formatées aux données utilisateur
        userData.ownedReservations = ownedReservationsFormatted;
        userData.registeredReservations = registeredReservationsFormatted;

        // Afficher les informations utilisateur
        templateUser(userData);

    } catch (err) {
        console.error("Erreur dans loadUser :", err);
        displayRequestResult("Erreur lors de la récupération des informations utilisateur.", "alert-danger");
    }
}

async function registerReservation(resaId) {
    resaId = await resaId.split('/')[1];
    const body = {};
    // (on envoie un body vide pour forcer l'en-tête "Content-Type")

    // <= Manquaient les backticks
    sendRequest(`/reservations/${resaId}/register`, 'POST', body)
        .then(response => {
            if (response.ok) {
                displayRequestResult("Inscription réussie!", "alert-success");
                loadReservationList(); // Recharge la liste des réservations
            } else {
                displayRequestResult("Erreur lors de l'inscription.", "alert-danger");
            }
        })
        .catch(err => {
            displayRequestResult("Erreur lors de l'inscription.", "alert-danger");
            console.error(err);
        });
}

async function unregisterReservation(resaId) {
    resaId = await resaId.split('/')[1];
    // <= Manquaient les backticks
    sendRequest(`/reservations/${resaId}/unregister`, 'DELETE')
        .then(response => {
            if (response.ok) {
                displayRequestResult("Désinscription réussie!", "alert-success");
                loadReservationList();
            } else {
                displayRequestResult("Erreur lors de la désinscription.", "alert-danger");
            }
        })
        .catch(err => {
            displayRequestResult("Erreur lors de la désinscription.", "alert-danger");
            console.error(err);
        });
}

function openUserUpdateModal() {
    document.getElementById('userUpdateModal').style.display = 'block';
}

function submitUserUpdate() {
    const updatedName = document.getElementById('userNameInput').value.trim();

    if (!updatedName) {
        displayRequestResult("Le nom ne peut pas être vide", "alert-danger");
        return;
    }

    // <= Manquaient les backticks
    sendRequest(`/users/${localUser.login}`, 'PUT', { name: updatedName })
        .then(response => {
            if (response.ok) {
                token = response.headers.get("Authorization").substring(7);
                console.log("In submitUserUpdate: Authorization = " + token);
                displayRequestResult("Utilisateur mis à jour avec succès", "alert-success");
                loadUser(localUser.login); // Recharge les données utilisateur
                closeModal();
            } else {
                throw new Error(`Erreur lors de la mise à jour : ${response.status}`);
            }
        })
        .catch(err => {
            displayRequestResult("Erreur lors de la mise à jour de l'utilisateur", "alert-danger");
            console.error(err);
        });
}

function closeModal() {
    document.getElementById('userUpdateModal').style.display = 'none';
}

function editReservation(resaId) {
    location.hash = `#editReservation/${resaId}`;
}

async function loadEditReservation(resaId) {
    try {
        const response = await sendRequest(`/reservations/${resaId}`, "GET");
        if (response.ok) {
            const reservation = await response.json();

            // Remplit le formulaire avec les données actuelles
            document.getElementById("editCourtId").value = reservation.courtId;
            document.getElementById("editStartDate").value = reservation.startTime.split("T")[0];
            document.getElementById("editStartTime").value = reservation.startTime.split("T")[1].substring(0, 5);
            document.getElementById("editDuration").value = Math.floor(
                (new Date(reservation.endTime) - new Date(reservation.startTime)) / 60000
            );
        } else {
            throw new Error("Erreur lors du chargement de la réservation");
        }
    } catch (err) {
        console.error("Erreur :", err);
        displayRequestResult("Erreur lors du chargement de la réservation", "alert-danger");
    }
}

async function submitReservationUpdate() {
    const resaId = location.hash.split("/")[2]; // Récupère l'ID de la réservation depuis l'URL
    const courtId = document.getElementById("editCourtId").value;
    const startDate = document.getElementById("editStartDate").value;
    const startTime = document.getElementById("editStartTime").value;
    const duration = document.getElementById("editDuration").value;

    // Crée l'objet de mise à jour
    const updatedReservation = {
        courtId: courtId,
        startTime: new Date(`${startDate}T${startTime}:00Z`).toISOString(),
        endTime: new Date(new Date(`${startDate}T${startTime}:00Z`).getTime() + duration * 60000).toISOString()
    };

    try {
        const response = await sendRequest(`/reservations/${resaId}`, "PUT", updatedReservation);
        if (response.ok) {
            displayRequestResult("Réservation mise à jour avec succès", "alert-success");
            location.hash = "#reservationList"; // Redirige vers la liste des réservations
        } else {
            throw new Error("Erreur lors de la mise à jour de la réservation");
        }
    } catch (err) {
        console.error("Erreur :", err);
        displayRequestResult("Erreur lors de la mise à jour de la réservation", "alert-danger");
    }
}