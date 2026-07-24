import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient, HttpParams } from '@angular/common/http';
import { TokenStorageService } from 'src/app/core/services/token-storage.service';
import { UtilisateurService } from 'src/services/utilisateur.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {
  // Onglets
  activeTab: 'profile' | 'password' | 'settings' = 'profile';
  
  // Formulaire de profil
  profileForm!: FormGroup;
  
  // Formulaire de mot de passe
  passwordForm!: FormGroup;
  submitted = false;
  isLoading = false;
  message = '';
  type: 'success' | 'danger' | '' = '';

  // Visibilité des mots de passe
  fieldTextTypeOld = false;
  fieldTextTypeNew = false;
  fieldTextTypeConfirm = false;

  // Photo de profil
  imagePreview: string | ArrayBuffer | null = null;
  selectedFile: File | null = null;

  // Données utilisateur
  currentUser: any = null;
  private currentUserUuid: string | null = null;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private tokenStorageService: TokenStorageService,
    private utilisateurService: UtilisateurService
  ) {}

  ngOnInit(): void {
    this.initializeForms();
    this.loadCurrentUser();
  }

  /**
   * Initialise les formulaires
   */
  private initializeForms(): void {
    // Formulaire de profil
    this.profileForm = this.fb.group({
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      adresse: [''],
      codeDeclarant: [''],
      codeNif: ['']
    });

    // Formulaire de mot de passe
    this.passwordForm = this.fb.group({
      oldPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    }, { validators: this.passwordsMatch });
  }

  /**
   * Charge les données de l'utilisateur actuel
   */
  private loadCurrentUser(): void {
  this.utilisateurService.getCurrentUser().subscribe({
    next: (user: any) => {
      console.log('Current user depuis API:', user);
      console.log('Propriétés disponibles:', Object.keys(user || {}));
      
      this.currentUser = user;
      this.currentUserUuid = user?.uuid || null;
      
      console.log('UUID extrait:', this.currentUserUuid);
      
      if (this.currentUser) {
        this.profileForm.patchValue({
          nom: this.currentUser.nom || '',
          prenom: this.currentUser.prenom || '',
          email: this.currentUser.email || '',
          telephone: this.currentUser.telephone || '',
          adresse: this.currentUser.adresse || '',
          codeDeclarant: this.currentUser.codeDeclarant || '',
          codeNif: this.currentUser.codeNif || ''
        });
      }
    },
    error: (error) => {
      console.error('Erreur lors du chargement de l\'utilisateur:', error);
    }
  });
}
  /**
   * Change l'onglet actif
   */
  setActiveTab(tab: 'profile' | 'password' | 'settings'): void {
    this.activeTab = tab;
    this.message = '';
    this.type = '';
  }

  /**
   * Getters pour les contrôles de formulaire
   */
  get f() { return this.passwordForm.controls; }
  get p() { return this.profileForm.controls; }

  /**
   * Toggle la visibilité des mots de passe
   */
  toggleFieldTextType(which: 'old' | 'new' | 'confirm'): void {
    if (which === 'old') this.fieldTextTypeOld = !this.fieldTextTypeOld;
    if (which === 'new') this.fieldTextTypeNew = !this.fieldTextTypeNew;
    if (which === 'confirm') this.fieldTextTypeConfirm = !this.fieldTextTypeConfirm;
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
   * Soumission du formulaire de profil
   */
  onSubmitProfile(): void {
    if (this.profileForm.valid && this.currentUserUuid) {
      this.isLoading = true;
      
      const profileData = this.profileForm.value;
      
      this.utilisateurService.updateUser(this.currentUserUuid, profileData).subscribe({
        next: (response) => {
          this.isLoading = false;
          this.showSuccessMessage('Profil mis à jour avec succès');
          this.loadCurrentUser(); // Recharger les données
        },
        error: (error) => {
          this.isLoading = false;
          this.showErrorMessage(error?.error?.message || 'Erreur lors de la mise à jour du profil');
        }
      });
    }
  }

  /**
   * Soumission du formulaire de mot de passe
   */
  onSubmitPassword(): void {
  console.log('=== DEBUT onSubmitPassword ===');
  console.log('Form valid:', this.passwordForm.valid);
  console.log('Form values:', this.passwordForm.value);
  console.log('Current user UUID:', this.currentUserUuid);
  console.log('Submitted:', this.submitted);
  
  this.submitted = true;
  this.message = '';
  this.type = '';

  if (!this.currentUserUuid) {
    console.log('❌ Pas d\'UUID utilisateur');
    this.showErrorMessage('Erreur: utilisateur non identifié');
    return;
  }

  if (this.passwordForm.invalid) {
    console.log('❌ Formulaire invalide');
    console.log('Erreurs:', this.passwordForm.errors);
    return;
  }

  console.log('✅ Envoi de la requête...');
  this.isLoading = true;

  this.utilisateurService.updatePassword(
    this.currentUserUuid,
    this.f['oldPassword'].value,
    this.f['newPassword'].value
  ).subscribe({
    next: (response) => {
      console.log('✅ Succès:', response);
      this.isLoading = false;
      this.showSuccessMessage('Mot de passe modifié avec succès');
      this.passwordForm.reset();
      this.submitted = false;
    },
    error: (error) => {
      console.error('❌ Erreur:', error);
      this.isLoading = false;
      this.showErrorMessage(error?.error?.message || 'Erreur lors de la modification du mot de passe');
    }
  });
}

  /**
   * Gestion du changement de fichier photo
   */
  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (!input.files || input.files.length === 0) return;
    
    this.selectedFile = input.files[0];
    const reader = new FileReader();
    reader.onload = () => this.imagePreview = reader.result;
    reader.readAsDataURL(this.selectedFile);
  }

  /**
   * Upload de la photo de profil
   */
  uploadPhoto(): void {
    if (!this.selectedFile || !this.currentUserUuid) return;
    
    const formData = new FormData();
    formData.append('file', this.selectedFile);

    this.http.post(`/api/utilisateurs/${this.currentUserUuid}/photo`, formData)
      .subscribe({
        next: () => {
          this.showSuccessMessage('Photo mise à jour avec succès');
        },
        error: (error) => {
          this.showErrorMessage('Erreur lors du chargement de la photo');
        }
      });
  }

  /**
   * Affiche un message de succès
   */
  private showSuccessMessage(message: string): void {
    this.type = 'success';
    this.message = message;
    
    Swal.fire({
      icon: 'success',
      title: 'Succès !',
      text: message,
      timer: 3000,
      timerProgressBar: true
    });
  }

  /**
   * Affiche un message d'erreur
   */
  private showErrorMessage(message: string): void {
    this.type = 'danger';
    this.message = message;
    
    Swal.fire({
      icon: 'error',
      title: 'Erreur !',
      text: message
    });
  }
}

