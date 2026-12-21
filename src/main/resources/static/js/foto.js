document.addEventListener("DOMContentLoaded", () => {
    
    const inputFoto = document.getElementById("foto")
    const previewFoto = document.getElementById("previewFoto")

    inputFoto.addEventListener("change", function () {
        const archivo = this.files[0]

        if (!archivo) return

        if (!archivo.type.startsWith("image/")) {
            this.value = ""
            return
        }

        const url = URL.createObjectURL(archivo)
        previewFoto.src = url
    })

})