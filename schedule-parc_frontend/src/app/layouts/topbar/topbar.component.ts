import { Component, OnInit, EventEmitter, Output, Inject, ViewChild, TemplateRef } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { EventService } from '../../core/services/event.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import { UtilisateurService } from 'src/services/utilisateur.service';
import Swal from 'sweetalert2';

//Logout
import { environment } from '../../../environments/environment';
import { KeycloakAuthService } from '../../core/services/keycloak-auth.service';
import { Router } from '@angular/router';
import { TokenStorageService } from '../../core/services/token-storage.service';

// Language
import { CookieService } from 'ngx-cookie-service';
import { LanguageService } from '../../core/services/language.service';
import { TranslateService } from '@ngx-translate/core';
import { allNotification, messages } from './data'
import { CartModel } from './topbar.model';
import { cartData } from './data';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';

@Component({
  selector: 'app-topbar',
  templateUrl: './topbar.component.html',
  styleUrls: ['./topbar.component.scss']
})
export class TopbarComponent implements OnInit {
  messages: any
  element: any;
  mode: string | undefined;
  @Output() mobileMenuButtonClicked = new EventEmitter();
  allnotifications: any
  flagvalue: any;
  valueset: any;
  countryName: any;
  cookieValue: any;
  userDisplayName = '';
  userRoleLabel = '';
  cartData!: CartModel[];
  total = 0;
  cart_length: any = 0;
  totalNotify: number = 0;
  newNotify: number = 0;
  readNotify: number = 0;
  isDropdownOpen = false;
  @ViewChild('removenotification') removenotification !: TemplateRef<any>;
  @ViewChild('changePasswordModal') changePasswordModal !: TemplateRef<any>;
  notifyId: any;

  // Formulaire de changement de mot de passe
  changePasswordForm!: FormGroup;
  passwordSubmitted = false;
  isChangingPassword = false;
  passwordMessage = '';
  passwordMessageType: 'success' | 'danger' | '' = '';

  // Visibilité des mots de passe
  showOldPassword = false;
  showNewPassword = false;
  showConfirmPassword = false;

  // Données utilisateur
  private currentUserUuid: string | null = null;

  constructor(@Inject(DOCUMENT) private document: any, private eventService: EventService, public languageService: LanguageService, private modalService: NgbModal,
    public _cookiesService: CookieService, public translate: TranslateService, private keycloakAuth: KeycloakAuthService,
    private router: Router, private TokenStorageService: TokenStorageService, private fb: FormBuilder, private http: HttpClient, private utilisateurService: UtilisateurService) { }

  ngOnInit(): void {
    this.loadConnectedUser();
    this.element = document.documentElement;
    
    // Initialiser le formulaire de changement de mot de passe
    this.initializeChangePasswordForm();

    // Cookies wise Language set
    this.cookieValue = this._cookiesService.get('lang');
    const val = this.listLang.filter(x => x.lang === this.cookieValue);
    this.countryName = val.map(element => element.text);
    if (val.length === 0) {
      if (this.flagvalue === undefined) { this.valueset = 'assets/images/flags/us.svg'; }
    } else {
      this.flagvalue = val.map(element => element.flag);
    }

    // Fetch Data
    this.allnotifications = allNotification;

    this.messages = messages;
    this.cartData = cartData;
    this.cart_length = this.cartData.length;
    this.cartData.forEach((item) => {
      var item_price = item.quantity * item.price
      this.total += item_price
    });
  }

  private loadConnectedUser(): void {
    this.refreshUserLabels();

    if (this.userDisplayName) {
      return;
    }

    if (this.keycloakAuth.isLoggedIn()) {
      this.keycloakAuth.ensureUserSynced().subscribe({
        next: () => this.refreshUserLabels(),
        error: () => this.refreshUserLabels(),
      });
    }
  }

  private refreshUserLabels(): void {
    const currentUser = this.TokenStorageService.getUser();
    this.currentUserUuid = currentUser?.uuid || currentUser?.id || null;
    this.userDisplayName = this.TokenStorageService.getUserDisplayName() || 'Utilisateur';
    this.userRoleLabel = this.formatRoleLabel(this.TokenStorageService.getRole());
  }

  private formatRoleLabel(role: string): string {
    if (!role) {
      return '';
    }
    return role
      .replace(/_/g, ' ')
      .toLowerCase()
      .replace(/\b\w/g, (char) => char.toUpperCase());
  }

  /**
   * Toggle the menu bar when having mobile screen
   */
  toggleMobileMenu(event: any) {
    document.querySelector('.hamburger-icon')?.classList.toggle('open')
    event.preventDefault();
    this.mobileMenuButtonClicked.emit();
  }

  /**
   * Fullscreen method
   */
  fullscreen() {
    document.body.classList.toggle('fullscreen-enable');
    if (
      !document.fullscreenElement && !this.element.mozFullScreenElement &&
      !this.element.webkitFullscreenElement) {
      if (this.element.requestFullscreen) {
        this.element.requestFullscreen();
      } else if (this.element.mozRequestFullScreen) {
        /* Firefox */
        this.element.mozRequestFullScreen();
      } else if (this.element.webkitRequestFullscreen) {
        /* Chrome, Safari and Opera */
        this.element.webkitRequestFullscreen();
      } else if (this.element.msRequestFullscreen) {
        /* IE/Edge */
        this.element.msRequestFullscreen();
      }
    } else {
      if (this.document.exitFullscreen) {
        this.document.exitFullscreen();
      } else if (this.document.mozCancelFullScreen) {
        /* Firefox */
        this.document.mozCancelFullScreen();
      } else if (this.document.webkitExitFullscreen) {
        /* Chrome, Safari and Opera */
        this.document.webkitExitFullscreen();
      } else if (this.document.msExitFullscreen) {
        /* IE/Edge */
        this.document.msExitFullscreen();
      }
    }
  }
  /**
* Open modal
* @param content modal content
*/
  openModal(content: any) {
    // this.submitted = false;
    this.modalService.open(content, { centered: true });
  }

  /**
  * Topbar Light-Dark Mode Change
  */
  changeMode(mode: string) {
    this.mode = mode;
    this.eventService.broadcast('changeMode', mode);

    switch (mode) {
      case 'light':
        document.documentElement.setAttribute('data-bs-theme', "light");
        break;
      case 'dark':
        document.documentElement.setAttribute('data-bs-theme', "dark");
        break;
      default:
        document.documentElement.setAttribute('data-bs-theme', "light");
        break;
    }
  }

  /***
   * Language Listing
   */
  listLang = [
    { text: 'English', flag: 'assets/images/flags/us.svg', lang: 'en' },
    { text: 'Española', flag: 'assets/images/flags/spain.svg', lang: 'es' },
    { text: 'Deutsche', flag: 'assets/images/flags/germany.svg', lang: 'de' },
    { text: 'Italiana', flag: 'assets/images/flags/italy.svg', lang: 'it' },
    { text: 'русский', flag: 'assets/images/flags/russia.svg', lang: 'ru' },
    { text: '中国人', flag: 'assets/images/flags/china.svg', lang: 'ch' },
    { text: 'français', flag: 'assets/images/flags/french.svg', lang: 'fr' },
    { text: 'Arabic', flag: 'assets/images/flags/ar.svg', lang: 'ar' },
  ];

  /***
   * Language Value Set
   */
  setLanguage(text: string, lang: string, flag: string) {
    this.countryName = text;
    this.flagvalue = flag;
    this.cookieValue = lang;
    this.languageService.setLanguage(lang);
  }

  /**
   * Logout the user
   */
  logout() {
    sessionStorage.removeItem('reference');
    this.keycloakAuth.logout();
  }

  windowScroll() {
    if (document.body.scrollTop > 80 || document.documentElement.scrollTop > 80) {
      const backToTopElement = document.getElementById("back-to-top");
      if (backToTopElement) {
        backToTopElement.style.display = "block";
      }
      document.getElementById('page-topbar')?.classList.add('topbar-shadow');
    } else {
      const backToTopElement = document.getElementById("back-to-top");
      if (backToTopElement) {
        backToTopElement.style.display = "none";
      }
      document.getElementById('page-topbar')?.classList.remove('topbar-shadow');
    }
  }

  // Delete Item
  deleteItem(event: any, id: any) {
    var price = event.target.closest('.dropdown-item').querySelector('.item_price').innerHTML;
    var Total_price = this.total - price;
    this.total = Total_price;
    this.cart_length = this.cart_length - 1;
    this.total > 1 ? (document.getElementById("empty-cart") as HTMLElement).style.display = "none" : (document.getElementById("empty-cart") as HTMLElement).style.display = "block";
    document.getElementById('item_' + id)?.remove();
  }

  toggleDropdown(event: Event) {
    event.stopPropagation();
    if (this.isDropdownOpen) {
      this.isDropdownOpen = false;
    } else {
      this.isDropdownOpen = true;
    }
  }
  // Search Topbar
  Search() {
    var searchOptions = document.getElementById("search-close-options") as HTMLAreaElement;
    var dropdown = document.getElementById("search-dropdown") as HTMLAreaElement;
    var input: any, filter: any, ul: any, li: any, a: any | undefined, i: any, txtValue: any;
    input = document.getElementById("search-options") as HTMLAreaElement;
    filter = input.value.toUpperCase();
    var inputLength = filter.length;

    if (inputLength > 0) {
      dropdown.classList.add("show");
      searchOptions.classList.remove("d-none");
      var inputVal = input.value.toUpperCase();
      var notifyItem = document.getElementsByClassName("notify-item");

      Array.from(notifyItem).forEach(function (element: any) {
        var notifiTxt = ''
        if (element.querySelector("h6")) {
          var spantext = element.getElementsByTagName("span")[0].innerText.toLowerCase()
          var name = element.querySelector("h6").innerText.toLowerCase()
          if (name.includes(inputVal)) {
            notifiTxt = name
          } else {
            notifiTxt = spantext
          }
        } else if (element.getElementsByTagName("span")) {
          notifiTxt = element.getElementsByTagName("span")[0].innerText.toLowerCase()
        }
        if (notifiTxt)
          element.style.display = notifiTxt.includes(inputVal) ? "block" : "none";

      });
    } else {
      dropdown.classList.remove("show");
      searchOptions.classList.add("d-none");
    }
  }

  /**
   * Search Close Btn
   */
  closeBtn() {
    var searchOptions = document.getElementById("search-close-options") as HTMLAreaElement;
    var dropdown = document.getElementById("search-dropdown") as HTMLAreaElement;
    var searchInputReponsive = document.getElementById("search-options") as HTMLInputElement;
    dropdown.classList.remove("show");
    searchOptions.classList.add("d-none");
    searchInputReponsive.value = "";
  }

  // Remove Notification
  checkedValGet: any[] = [];
  onCheckboxChange(event: any, id: any) {
    this.notifyId = id
    var result;
    if (id == '1') {
      var checkedVal: any[] = [];
      for (var i = 0; i < this.allnotifications.length; i++) {
        if (this.allnotifications[i].state == true) {
          result = this.allnotifications[i].id;
          checkedVal.push(result);
        }
      }
      this.checkedValGet = checkedVal;
    } else {
      var checkedVal: any[] = [];
      for (var i = 0; i < this.messages.length; i++) {
        if (this.messages[i].state == true) {
          result = this.messages[i].id;
          checkedVal.push(result);
        }
      }
      this.checkedValGet = checkedVal;
    }
    checkedVal.length > 0 ? (document.getElementById("notification-actions") as HTMLElement).style.display = 'block' : (document.getElementById("notification-actions") as HTMLElement).style.display = 'none';
  }

  notificationDelete() {
    if (this.notifyId == '1') {
      for (var i = 0; i < this.checkedValGet.length; i++) {
        for (var j = 0; j < this.allnotifications.length; j++) {
          if (this.allnotifications[j].id == this.checkedValGet[i]) {
            this.allnotifications.splice(j, 1)
          }
        }
      }
    } else {
      for (var i = 0; i < this.checkedValGet.length; i++) {
        for (var j = 0; j < this.messages.length; j++) {
          if (this.messages[j].id == this.checkedValGet[i]) {
            this.messages.splice(j, 1)
          }
        }
      }
    }
    this.calculatenotification()
    this.modalService.dismissAll();
  }

  calculatenotification() {
    this.totalNotify = 0;
    this.checkedValGet = []

    this.checkedValGet.length > 0 ? (document.getElementById("notification-actions") as HTMLElement).style.display = 'block' : (document.getElementById("notification-actions") as HTMLElement).style.display = 'none';
    if (this.totalNotify == 0) {
      document.querySelector('.empty-notification-elem')?.classList.remove('d-none')
    }
  }

  /**
   * Initialise le formulaire de changement de mot de passe
   */
  private initializeChangePasswordForm(): void {
    this.changePasswordForm = this.fb.group({
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    }, { validators: this.passwordsMatch });
  }

  /**
   * Validation des mots de passe
   */
  passwordsMatch(group: FormGroup) {
    const newPass = group.get('newPassword')?.value;
    const confirm = group.get('confirmPassword')?.value;
    return newPass === confirm ? null : { mismatch: true };
  }

  /**
   * Ouvre le modal de changement de mot de passe
   */
  openChangePasswordModal(): void {
    this.passwordSubmitted = false;
    this.passwordMessage = '';
    this.passwordMessageType = '';
    this.changePasswordForm.reset();
    this.showOldPassword = false;
    this.showNewPassword = false;
    this.showConfirmPassword = false;
    
    this.modalService.open(this.changePasswordModal, { 
      size: 'md', 
      centered: true,
      backdrop: 'static',
      keyboard: false
    });
  }

  /**
   * Toggle la visibilité des mots de passe
   */
  togglePasswordVisibility(which: 'old' | 'new' | 'confirm'): void {
    if (which === 'old') this.showOldPassword = !this.showOldPassword;
    if (which === 'new') this.showNewPassword = !this.showNewPassword;
    if (which === 'confirm') this.showConfirmPassword = !this.showConfirmPassword;
  }

  /**
   * Soumission du formulaire de changement de mot de passe
   */
  onChangePasswordSubmit(): void {
    this.passwordSubmitted = true;
    this.passwordMessage = '';
    this.passwordMessageType = '';

    if (!this.currentUserUuid || this.changePasswordForm.invalid) {
      this.passwordMessage = 'Veuillez remplir tous les champs correctement';
      this.passwordMessageType = 'danger';
      return;
    }

    this.isChangingPassword = true;

    this.utilisateurService.updatePassword(
      this.currentUserUuid,
      this.changePasswordForm.get('oldPassword')?.value,
      this.changePasswordForm.get('newPassword')?.value
    ).subscribe({
      next: () => {
        this.isChangingPassword = false;
        this.passwordMessage = 'Mot de passe modifié avec succès';
        this.passwordMessageType = 'success';
        
        // Fermer le modal après 2 secondes
        setTimeout(() => {
          this.modalService.dismissAll();
          this.showSuccessMessage('Mot de passe modifié avec succès');
        }, 2000);
      },
      error: (error) => {
        this.isChangingPassword = false;
        this.passwordMessage = error?.error?.message || 'Erreur lors de la modification du mot de passe';
        this.passwordMessageType = 'danger';
      }
    });
  }

  /**
   * Affiche un message de succès
   */
  private showSuccessMessage(message: string): void {
    Swal.fire({
      icon: 'success',
      title: 'Succès !',
      text: message,
      timer: 3000,
      timerProgressBar: true
    });
  }
}
