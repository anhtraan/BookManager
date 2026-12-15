<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
</main>
<div class="cover-modal" id="coverModal" aria-hidden="true">
    <img id="coverModalImg" src="" alt="Ảnh bìa sách">
</div>
<footer class="footer">
    Hệ thống Quản lý Thư viện Sách &bull; Jakarta EE &amp; JSTL
</footer>
<script>
(function () {
    var toggle = document.getElementById('navToggle');
    var navLinks = document.getElementById('navLinks');
    if (toggle && navLinks) {
        toggle.addEventListener('click', function () {
            var isOpen = navLinks.classList.toggle('open');
            toggle.classList.toggle('open', isOpen);
            toggle.setAttribute('aria-expanded', isOpen ? 'true' : 'false');
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && navLinks.classList.contains('open')) {
                navLinks.classList.remove('open');
                toggle.classList.remove('open');
                toggle.setAttribute('aria-expanded', 'false');
            }
        });
    }

    var modal = document.getElementById('coverModal');
    var modalImg = document.getElementById('coverModalImg');
    if (modal && modalImg) {
        document.addEventListener('click', function (e) {
            var target = e.target;
            if (target && target.tagName === 'IMG' && target.classList.contains('book-cover')) {
                modalImg.src = target.src;
                modalImg.alt = target.alt || 'Ảnh bìa sách';
                modal.classList.add('open');
                modal.setAttribute('aria-hidden', 'false');
            } else if (modal.classList.contains('open')) {
                modal.classList.remove('open');
                modal.setAttribute('aria-hidden', 'true');
            }
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && modal.classList.contains('open')) {
                modal.classList.remove('open');
                modal.setAttribute('aria-hidden', 'true');
            }
        });
    }
})();
</script>
</body>
</html>

