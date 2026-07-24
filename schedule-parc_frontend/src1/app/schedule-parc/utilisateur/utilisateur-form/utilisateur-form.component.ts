import { Component, Directive, ElementRef, HostListener, Input } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { NgbActiveModal, NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { Utilisateur } from 'src/models/Utilisateur';
import { UtilisateurService } from 'src/services/utilisateur.service';


@Component({
  selector: 'app-utilisateur-form',
  templateUrl: './utilisateur-form.component.html',
  styleUrl: './utilisateur-form.component.scss'
})
export class UtilisateurFormComponent {
  @Input() title: string = 'Utilisateur';

   utilisateur = new Utilisateur
  
  userForm: FormGroup;
  imagePreview: string | ArrayBuffer | null = null;
  selectedFile: File | null = null;
  submitting = false;
  errorMessage: string | null = null;
  
  constructor(
    private fb: FormBuilder,
    private userService: UtilisateurService,
    public activeModal: NgbModal,
  ) {
    this.userForm = this.fb.group({
      username: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      prenom: ['', Validators.required, this.lettersOnlyValidator ],
      nom: ['', Validators.required],
      telephone: ['', Validators.required,  Validators.pattern(/^\d{6}$/),Validators.minLength(9),
      Validators.maxLength(9)],
      codeDeclarant: [''],
      role: ['', Validators.required],
      photo: [null]
    });
  }
  
  ngOnInit(): void {}
  
  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    
    if (input.files && input.files.length) {
      this.selectedFile = input.files[0];
      
      // Prévisualisation de l'image
      const reader = new FileReader();
      reader.onload = () => {
        this.imagePreview = reader.result;
      };
      reader.readAsDataURL(this.selectedFile);
    }
  }
  
  onSubmit(): void {
    if (this.userForm.invalid) {
      this.userForm.markAllAsTouched();
      return;
    }
    
    this.submitting = true;
    this.errorMessage = null;
    
    const formData = new Utilisateur();
    
    // Ajouter les champs du formulaire
    // formData.append('username', this.userForm.get('username')!.value);
    // formData.append('email', this.userForm.get('email')!.value);
    // formData.append('firstName', this.userForm.get('firstName')!.value);
    // formData.append('lastName', this.userForm.get('lastName')!.value);
    
    // Ajouter la photo si présente
    // if (this.selectedFile) {
    //   formData.append('photo', this.selectedFile, this.selectedFile.name);
    // }

    this.utilisateur.username = this.userForm.get('username')!.value;
    this.utilisateur.email = this.userForm.get('email')!.value;
    this.utilisateur.prenom = this.userForm.get('prenom')!.value;
    this.utilisateur.nom = this.userForm.get('nom')!.value;
    this.utilisateur.telephone = this.userForm.get('telephone')!.value;
    this.utilisateur.codeDeclarant = this.userForm.get('codeDeclarant')!.value;
    let role  =this.userForm.get('role')!.value;
    this.utilisateur.roles.push(role)
    this.utilisateur.enabled = true;
    this.utilisateur.nonExpired = true;
    this.utilisateur.nonLocked = true;
    this.utilisateur.declarantDto.codeDeclarant = this.userForm.get('codeDeclarant')!.value;
    console.log(role);
    this.utilisateur.photoUrl = "N/A";
    
    console.log(this.utilisateur)
    this.userService.addUser(this.utilisateur).subscribe(
      () => {
        this.submitting = false;
        this.activeModal.dismissAll()
      },
      error => {
        this.submitting = false;
        this.errorMessage = error.error?.message || 'Une erreur est survenue lors de la création de l\'utilisateur';
        console.error('Erreur lors de l\'ajout de l\'utilisateur', error);
      }
    );
  }



  displayDeclarant(): boolean {
    if(this.userForm.get('role')?.value === 'DECLARANT'){
     // this.userForm.addControl('codeDeclarant', this.fb.control('', Validators.required));
    }
    console.log(this.userForm.get('role')?.value)
    return this.userForm.get('role')?.value === 'DECLARANT';
  }

  // Validateur personnalisé pour accepter seulement les lettres
  lettersOnlyValidator(control: AbstractControl): {[key: string]: any} | null {
    const lettersPattern = /^[a-zA-ZÀ-ÿ\s]*$/; // Inclut les accents et espaces
    if (control.value && !lettersPattern.test(control.value)) {
      return { 'lettersOnly': true };
    }
    return null;
  }

  // Méthode pour empêcher la saisie de caractères non autorisés
  onKeyPress(event: KeyboardEvent): boolean {
    const char = String.fromCharCode(event.which);
    const lettersPattern = /^[a-zA-ZÀ-ÿ\s]$/;
    
    if (!lettersPattern.test(char)) {
      event.preventDefault();
      return false;
    }
    return true;
  }


  // Limiter la longueur pendant la saisie
  onInput(event: any): void {
    const maxLength = 10;
    if (event.target.value.length > maxLength) {
      event.target.value = event.target.value.slice(0, maxLength);
      this.userForm.get('prenom')?.setValue(event.target.value);
      this.userForm.get('nom')?.setValue(event.target.value);
    }
  }


  // Méthode pour ne permettre que les chiffres
  onlyNumbers(event: KeyboardEvent): boolean {
    const charCode = event.which ? event.which : event.keyCode;
    
    // Permettre les touches de contrôle (backspace, delete, tab, etc.)
    if (charCode === 8 || charCode === 9 || charCode === 46 || 
        charCode === 37 || charCode === 39 || charCode === 35 || charCode === 36) {
      return true;
    }
    
    // Vérifier si c'est un chiffre (0-9)
    if (charCode < 48 || charCode > 57) {
      event.preventDefault();
      return false;
    }
    
    // Vérifier la longueur maximale
    const input = event.target as HTMLInputElement;
 
     // return false;
    
    
    return true;
  }

  // Méthode pour gérer le collage
  onPaste(event: ClipboardEvent): void {
    const clipboardData = event.clipboardData?.getData('text') || '';
    
    // Vérifier si le texte collé contient seulement des chiffres
    if (!/^\d+$/.test(clipboardData)) {
      event.preventDefault();
      return;
    }
    
    // Vérifier la longueur
   
     // event.preventDefault();
      return;
   // }
  }


  close(){
    this.activeModal.dismissAll();
  }

  
}
