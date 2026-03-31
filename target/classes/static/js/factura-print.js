document.addEventListener('DOMContentLoaded', function () {
    var printButton = document.querySelector('.js-print-factura');

    if (printButton) {
        printButton.addEventListener('click', function () {
            window.print();
        });
    }
});
