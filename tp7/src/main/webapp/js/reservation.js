function handleAddCommentClick(reservationId) {
    // Demander à l'utilisateur d'entrer un commentaire
    const commentContent = prompt("Entrez votre commentaire:");

    if (commentContent) {
        addCommentToReservation(reservationId, commentContent);
    }
}

function addCommentToReservation(reservationId, commentContent) {
    const userId = localUser.id;

    const data = {
        authorId: userId,
        content: commentContent
    };
    sendRequest(`/reservations/${reservationId}/comments`, 'POST', data)
        .then(response => {
            if (response.ok || response.status === 304) {
                return response.json();
            } else {
                throw new Error("Erreur lors de l'ajout du commentaire.");
            }
        })
        .then(() => {
            loadReservation(reservationId);
        })
        .catch(error => {
            console.error("Erreur :", error);
            displayRequestResult("Erreur lors de l'ajout du commentaire", "alert-danger");
        });
}