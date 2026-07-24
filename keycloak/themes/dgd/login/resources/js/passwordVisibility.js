document.querySelectorAll('[data-password-toggle]').forEach((button) => {
  const input = document.getElementById(button.getAttribute('aria-controls'));
  if (!input) return;

  button.addEventListener('click', () => {
    const isPassword = input.type === 'password';
    input.type = isPassword ? 'text' : 'password';
    button.classList.toggle('is-visible', isPassword);
    button.setAttribute(
      'aria-label',
      isPassword ? button.dataset.labelHide : button.dataset.labelShow
    );
  });
});
