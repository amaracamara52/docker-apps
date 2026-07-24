import { DatePipe } from '@angular/common';
import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { set } from 'lodash';
import { BonSortie } from 'src/models/BonSortie';
import { BonSortie_1 } from 'src/models/BonSortie_1';
import { Declaration } from 'src/models/Declaration';
import { Declaration_1 } from 'src/models/Declaration_1';
import { DetailBonSortie } from 'src/models/DetailBonSortie';
import { DetailBonSortie_1 } from 'src/models/DetailBonSortie_1';
import { Utilisateur } from 'src/models/Utilisateur';
import { DeclarationService } from 'src/services/declaration.service';
import { ScheduleService } from 'src/services/schedule.service';
import { UtilisateurService } from 'src/services/utilisateur.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-declaration-form',
  templateUrl: './declaration-form.component.html',
  styleUrl: './declaration-form.component.scss',
  providers: [DatePipe]
})
export class DeclarationFormComponent {
 bonSortie = new BonSortie();
 bonSortie_1 = new BonSortie_1();
 detailBonSortie_1 = new DetailBonSortie_1();
  declarationForm: FormGroup;
  declaration_1 = new Declaration_1();
  utilisateur = new Utilisateur();
  detailBonSorties: DetailBonSortie[] = [];
  
  // États du formulaire
  isSubmitting = false;
  isSearching = false;
  private currentSubmissionId: string | null = null;
  
  // États des étapes progressives
  step1Completed = false; // Année remplie
  step2Completed = false; // Bureau sélectionné
  step3Completed = false; // Liquidation remplie
  step4Completed = false; // Déclaration chargée
  step5Completed = false; // Bon de sortie sélectionné
  step6Completed = false; // Conteneurs chargés
  
  // États de chargement
  isLoadingDeclaration = false;
  isLoadingBonSortie = false;
  isLoadingContainers = false;

  offices = ["GNB01","GNB02","GNB03","GNB04","GNB05","GNB06","GNB07","GNB08",
    "GNB09","GNB10","GNB11","GNB12","GNB13","GNB14","GNB15","GNB16","GNB17",
    "GNB18","GNB19","GNB20","GNB21","GNB22","GNB43","GNB48","GNB49"];

  options = [
    { value: '', label: '' },
    { value: 'option1', label: 'Option 1' },
    { value: 'option2', label: 'Option 2' },
    { value: 'option3', label: 'Option 3' }
  ];
  value:any;
  parentProperty: any;
  bonSorties: BonSortie[]= [];

  constructor(private fb: FormBuilder,private scheduleService: ScheduleService,private declarationService:DeclarationService,private router:Router, private modalService: NgbModal,private utilisateurService:UtilisateurService,private datePipe: DatePipe) {
    this.declarationForm = this.fb.group({
      codeDeclarant: [{value: '', disabled: true}, Validators.required],
      codeNif: [{value: '', disabled: true}, [Validators.required, Validators.pattern('^[0-9]{10}$')]],
      libelleDeclarant: [{value: '', disabled: true}, Validators.required],
      anneeDeclaration: ['', [Validators.required, Validators.pattern('^[0-9]{4}$')]],
      codeBureau: ['', Validators.required],
      numeroBl: ['', Validators.required],
      bureau: [{value: '', disabled: true}, Validators.required],
      reference: [{value: '', disabled: true}, Validators.required],
      montantLiquidation: [{value: '', disabled: true}, [Validators.required, Validators.min(0)]],
      numeroQuittance: [{value: '', disabled: true}, Validators.required,],
      statusSortie: [{value: '', disabled: true}, Validators.required],
      numeroBonSortie: ['',Validators.required],
      dateEmission: [{ value: '2025-02-05', disabled: true }]
    });
  }
  ngOnInit(): void {
    //this.getDeclarationEnMemory();
    this.getLogin();
    this.setupFormListeners();
  }

  // Configuration des écouteurs de changements de formulaire
  setupFormListeners(): void {
    // Écouter les changements sur l'année
    this.declarationForm.get('anneeDeclaration')?.valueChanges.subscribe(value => {
      this.step1Completed = !!value && value.toString().length === 4;
      this.updateStepStates();
    });

    // Écouter les changements sur le bureau
    this.declarationForm.get('codeBureau')?.valueChanges.subscribe(value => {
      this.step2Completed = !!value;
      this.updateStepStates();
    });

    // Écouter les changements sur le numéro BL
    this.declarationForm.get('numeroBl')?.valueChanges.subscribe(value => {
      this.step3Completed = !!value;
      this.updateStepStates();
    });

    // Écouter les changements sur le bon de sortie
    this.declarationForm.get('numeroBonSortie')?.valueChanges.subscribe(value => {
      this.step5Completed = !!value;
      this.updateStepStates();
    });
  }

  // Mise à jour des états des étapes
  updateStepStates(): void {
    // Réinitialiser les étapes suivantes si une étape précédente est incomplète
    if (!this.step1Completed) {
      this.step2Completed = false;
      this.step3Completed = false;
      this.step4Completed = false;
      this.step5Completed = false;
      this.step6Completed = false;
    } else if (!this.step2Completed) {
      this.step3Completed = false;
      this.step4Completed = false;
      this.step5Completed = false;
      this.step6Completed = false;
    } else if (!this.step3Completed) {
      this.step4Completed = false;
      this.step5Completed = false;
      this.step6Completed = false;
    }
  }

  getLogin(){
    this.utilisateurService.currentLogin().subscribe(res => {
      this.utilisateur = res
    })
  }
  onSubmit() {
    const timestamp = new Date().toISOString();
    const submissionId = `sub_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`;
    
    console.log(`🖱️ [${timestamp}] Clic sur le bouton Valider - isSubmitting:`, this.isSubmitting, 'ID:', submissionId);
    
    // Protection contre les clics multiples
    if (this.isSubmitting || this.currentSubmissionId !== null) {
      console.log(`❌ [${timestamp}] Enregistrement déjà en cours, clic ignoré - ID actuel:`, this.currentSubmissionId);
      return;
    }

    if (this.declarationForm.valid) {
      console.log(`✅ [${timestamp}] Formulaire valide, démarrage de l'enregistrement - ID:`, submissionId);
      this.isSubmitting = true;
      this.currentSubmissionId = submissionId;
      this.procederEnregistrement(submissionId);
    } else {
      console.log(`❌ [${timestamp}] Formulaire invalide`);
      this.afficherErreurFormulaire();
    }
  }

  // Méthodes de validation améliorées
  isFieldInvalid(fieldName: string): boolean {
    const field = this.declarationForm.get(fieldName);
    return !!(field && field.invalid && (field.dirty || field.touched));
  }

  isFieldValid(fieldName: string): boolean {
    const field = this.declarationForm.get(fieldName);
    return !!(field && field.valid && (field.dirty || field.touched));
  }

  // Calcul du progrès du formulaire
  getFormProgress(): number {
    const totalFields = 4; // Champs obligatoires principaux
    let completedFields = 0;
    
    if (this.declarationForm.get('anneeDeclaration')?.value) completedFields++;
    if (this.declarationForm.get('codeBureau')?.value) completedFields++;
    if (this.declarationForm.get('numeroBl')?.value) completedFields++;
    if (this.declarationForm.get('numeroBonSortie')?.value) completedFields++;
    
    return Math.round((completedFields / totalFields) * 100);
  }

  // Gestion du changement du numéro BL
  onNumeroBlChange(): void {
    this.isSearching = true;
    // Réinitialiser les champs dépendants
    this.declarationForm.patchValue({
      numeroBonSortie: '',
      dateEmission: ''
    });
    this.detailBonSorties = [];
    this.bonSorties = [];
  }

  // Réinitialisation du formulaire
  resetForm(): void {
    this.declarationForm.reset();
    this.detailBonSorties = [];
    this.bonSorties = [];
    this.isSubmitting = false;
    this.isSearching = false;
    
    // Réinitialiser les valeurs par défaut
    this.declarationForm.patchValue({
      dateEmission: '2025-02-05'
    });
  }
  procederEnregistrement(submissionId: string): void {
    const timestamp = new Date().toISOString();
    
    // Protection supplémentaire contre les appels multiples
    if (this.isSubmitting === false || this.currentSubmissionId !== submissionId) {
      console.log(`❌ [${timestamp}] Tentative d'enregistrement invalide - isSubmitting:`, this.isSubmitting, 'ID attendu:', submissionId, 'ID actuel:', this.currentSubmissionId);
      return;
    }

    console.log(`🚀 [${timestamp}] Début de l'enregistrement - ID:`, submissionId, 'isSubmitting:', this.isSubmitting);

    try {
      // Préparer les données
      this.declaration_1.annee = this.declarationForm.value.anneeDeclaration;
      this.declaration_1.numbl = this.declarationForm.value.numeroBl;
      this.declaration_1.codeOffice = this.declarationForm.value.codeBureau;
      this.declaration_1.bonSortieSydoniaDto.dateSortie = this.declarationForm.value.dateEmission;
      this.declaration_1.bonSortieSydoniaDto.refbonsortie = this.declarationForm.value.numeroBonSortie;
      this.declaration_1.bonSortieSydoniaDto.detailBonSortieSidonyaDtos = this.bonSortie_1.detailBonSortieSidonyaDtos;

      console.log(this.declaration_1)
      
      console.log('Formulaire soumis :', this.declaration_1);

      // Afficher un loader pendant l'enregistrement
      Swal.fire({
        title: 'Enregistrement en cours...',
        html: 'Veuillez patienter',
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading(null);
        }
      });

      console.log(`📤 [${timestamp}] Appel à createDeclaration...`);
      this.declarationService.createDeclaration(this.declaration_1).subscribe({
        next: (res) => {
          console.log(`✅ [${submissionId}] Réponse du backend:`, res.uuid);
          this.isSubmitting = false;
          this.currentSubmissionId = null;
          Swal.fire({
            icon: 'success',
            title: 'Succès !',
            text: 'La déclaration a été enregistrée avec succès',
            confirmButtonColor: '#28a745',
            timer: 2000,
            timerProgressBar: true,
            showClass: {
              popup: 'animate__animated animate__fadeInDown'
            },
            hideClass: {
              popup: 'animate__animated animate__fadeOutUp'
            }
          }).then(() => {
            this.removeItem('reference');
            this.removeItem('anneeDeclaration');
            this.removeItem('codeBureau');
            this.removeItem('numeroBl');
            this.declaration_1 = new Declaration_1();
            this.bonSortie_1 = new BonSortie_1();
            this.detailBonSortie_1 = new DetailBonSortie_1();
            this.router.navigate(['/douane/segment-general']);
          });
        },
        error: (error) => {
          this.isSubmitting = false;
          this.currentSubmissionId = null;
          console.error(`❌ [${submissionId}] Erreur lors de l'enregistrement:`, error);
          
          Swal.fire({
            icon: 'error',
            title: 'Erreur',
            text: 'Une erreur est survenue lors de l\'enregistrement.',
            confirmButtonColor: '#dc3545'
          });
        }
      });
    } catch (error) {
      this.isSubmitting = false;
      this.currentSubmissionId = null;
      console.error(`❌ [${submissionId}] Erreur lors de la préparation des données:`, error);
      Swal.fire({
        icon: 'error',
        title: 'Erreur',
        text: 'Une erreur est survenue lors de la préparation des données.',
        confirmButtonColor: '#dc3545'
      });
    }
  }

  afficherErreurFormulaire(): void {
    const champsInvalides: string[] = [];
    Object.keys(this.declarationForm.controls).forEach(key => {
      const control = this.declarationForm.get(key);
      if (control && control.errors && control.enabled) {
        champsInvalides.push(this.obtenirNomChamp(key));
      }
    });

    Swal.fire({
      icon: 'warning',
      title: 'Formulaire incomplet',
      html: `
        <p>Veuillez remplir les champs obligatoires suivants :</p>
        <ul class="text-start">
          ${champsInvalides.map(champ => `<li>${champ}</li>`).join('')}
        </ul>
      `,
      confirmButtonColor: '#ffc107',
      confirmButtonText: 'Compris'
    });
  }

  // ✅ NOUVEAU: Méthode helper pour obtenir les noms de champs lisibles
  obtenirNomChamp(key: string): string {
    const noms: { [key: string]: string } = {
      'anneeDeclaration': 'Année de déclaration',
      'codeBureau': 'Code bureau',
      'numeroBl': 'Numéro BL',
      'numeroBonSortie': 'Numéro bon de sortie',
      'codeDeclarant': 'Code déclarant',
      'codeNif': 'Code NIF',
      'reference': 'Référence',
      'montantLiquidation': 'Montant liquidation',
      'numeroQuittance': 'Numéro quittance'
    };
    return noms[key] || key;
  }

  numberOnly(event: any): boolean {
    const charCode = (event.which) ? event.which : event.keyCode;
    if (charCode > 31 && (charCode < 48 || charCode > 57)) {
      return false; // Bloque les caractères non numériques
    }
    return true; // Autorise les caractères numériques
  }

  // ✅ MODIFIÉ: Gestion des étapes progressives avec indicateurs de chargement
  getDeclaration(){
    // Vérifier que toutes les étapes précédentes sont complétées
    if (!this.step1Completed || !this.step2Completed || !this.step3Completed) {
      return;
    }

    this.isLoadingDeclaration = true;
    this.isSearching = true;
    this.removeItem('reference');
    
    // Réinitialiser les étapes suivantes
    this.step4Completed = false;
    this.step5Completed = false;
    this.step6Completed = false;
    this.detailBonSorties = [];
    this.bonSorties = [];
    
    let reference = this.declarationForm.value.anneeDeclaration+this.declarationForm.value.codeBureau+"L"+this.declarationForm.value.numeroBl;
    
    sessionStorage.setItem('reference', JSON.stringify(reference)); 
    sessionStorage.setItem('anneeDeclaration', JSON.stringify(this.declarationForm.value.anneeDeclaration)); 
    sessionStorage.setItem('codeBureau', JSON.stringify(this.declarationForm.value.codeBureau)); 
    sessionStorage.setItem('numeroBl', JSON.stringify(this.declarationForm.value.numeroBl)); 
    
    let ref = sessionStorage.getItem('reference');
    console.log(ref)
    this.getLogin();
    
    if (ref) {
      const value = JSON.parse(ref);
      console.log(value);
      
      this.scheduleService.getDeclaration(value).subscribe({
        next: (res) => {
          this.isLoadingDeclaration = false;
          this.isSearching = false;
          console.log(res)
          
          if(this.utilisateur.codeDeclarant == res.codeDeclarant){
            this.declaration(res)
            
            this.declarationForm.patchValue({
              codeDeclarant: res.codeDeclarant,
              codeNif: res.codeEntreprise,
              libelleDeclarant: res.office,
              bureau: res.codeOffice,
              reference: res.refLiquidation,
              montantLiquidation: res.montant,
              numeroQuittance: res.numeroQuittance,
              statusSortie: ''
            })
            
            // Marquer l'étape 4 comme terminée
            this.step4Completed = true;
          } else {
            this.declarationForm.patchValue({
              codeDeclarant: '',
              codeNif: '',
              libelleDeclarant: '',
              bureau: '',
              reference: '',
              montantLiquidation: '',
              numeroQuittance: '',
              statusSortie: ''
            })

            Swal.fire({
              icon: 'error',
              title: 'Accès refusé !',
              text: 'Vous n\'êtes pas autorisé à accéder à cette déclaration',
              confirmButtonColor: '#dc3545',
              timer: 5000,
              timerProgressBar: true
            }).then(() => {
              this.removeItem('reference')
              this.router.navigate(['/douane/segment-general-form'])
            })
          }  
        },
        error: (error) => {
          this.isLoadingDeclaration = false;
          this.isSearching = false;
          console.error('Erreur lors de la recherche de déclaration:', error);
          Swal.fire({
            icon: 'error',
            title: 'Erreur de recherche',
            text: 'Impossible de récupérer les informations de la déclaration',
            confirmButtonColor: '#dc3545'
          });
        }
      })

      this.isLoadingBonSortie = true;
      this.scheduleService.getBonSortie(value).subscribe({
        next: (res) => {
          this.isLoadingBonSortie = false;
          console.log(res)
          this.bonSorties = res;
        },
        error: (error) => {
          this.isLoadingBonSortie = false;
          console.error('Erreur lors de la récupération des bons de sortie:', error);
          this.bonSorties = [];
        }
      })
    }
  }

  getDeclarationEnMemory(){
    let ref = sessionStorage.getItem('reference');
   console.log(ref)

   if (ref) {
     const value = JSON.parse(ref);
     console.log(value);
      this.scheduleService.getDeclaration(value).subscribe(res => {

      this.declaration(res);
     // console.log(res)
      this.declarationForm.patchValue({
        codeDeclarant: res.codeDeclarant,
        codeNif: res.codeEntreprise,
        libelleDeclarant: res.office,
        bureau: res.codeOffice,
        reference: res.refLiquidation,
        montantLiquidation: res.montant,
        numeroQuittance: res.numeroQuittance,
        numeroBonSortie: [{ value: 'BS2024001', disabled: true }],
        dateEmission: [{ value: '2025-02-05', disabled: true }],
        statusSortie: ''
      })
     })
     
     this.scheduleService.getBonSortie(value).subscribe(res => {
      console.log(res)
      this.bonSorties = res;
    })

   }
  }

  declaration(res: Declaration){
    console.log(res)
    this.declaration_1.quitance = res.numeroQuittance;
    this.declaration_1.refDeclarant = res.refLiquidation;
    this.declaration_1.montant = res.montant;
    this.declaration_1.office = res.office;
    this.declaration_1.codeOffice = res.codeOffice;
    this.declaration_1.dateLiquidation = res.dateLiquidation;
    this.declaration_1.dateQuittance = res.dateQuittance;
  }

  removeItem(key: string): void {
    sessionStorage.removeItem(key);
  }

  formatDateForDateInput(dateString: string): string {
    if (!dateString) return '';
    
    try {
      const date = new Date(dateString);
      // Check if it's a valid date
      if (isNaN(date.getTime())) return '';
      
      // Format as YYYY-MM-DD
      const year = date.getFullYear();
      // Add leading zero if month/day is single digit
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      
      return `${year}-${month}-${day}`;
    } catch (error) {
      console.error('Error formatting date:', error);
      return '';
    }
  }

  openModalContainer(content: any){
    console.log(this.declaration_1)
    this.parentProperty = this.bonSortie_1;
    this.modalService.open(content, { size: 'xl', centered: true });
  }

  closeModal(): void {
    this.modalService.dismissAll();
  }

  getDetailBonSortie(numeroBon: String){
    // Vérifier que l'étape précédente est terminée
    if (!this.step4Completed) {
      return;
    }

    // Éviter les appels multiples pendant le chargement
    if (this.isLoadingContainers) {
      return;
    }

    this.isLoadingContainers = true;
    this.step6Completed = false;
    this.detailBonSorties = []; // Réinitialiser la liste des conteneurs
    this.bonSortie_1.detailBonSortieSidonyaDtos = []; // Réinitialiser aussi les détails
    
    console.log(this.declarationForm.controls['reference'].value)
    this.scheduleService.getBonSortie(this.declarationForm.controls['reference'].value).subscribe(res => {

        res.map(bon => {
          if(bon.numeroBonSortie == numeroBon){
            this.declarationForm.patchValue({
              dateEmission: this.formatDate(bon.dateSortie)
            })
          }
        })
    
        this.scheduleService.getDetailBonSortie(this.declarationForm.controls['reference'].value,numeroBon).subscribe(res => {
          this.detailBonSorties = res;
          this.isLoadingContainers = false;
          // Ne marquer l'étape 6 comme terminée que si des conteneurs sont présents
          this.step6Completed = res && res.length > 0;
          
          // Réinitialiser la liste des détails
          this.bonSortie_1.detailBonSortieSidonyaDtos = [];
          
          // Traiter chaque conteneur une seule fois
          if (res && res.length > 0) {
            res.forEach((detail: any) => {
              const newDetail = new DetailBonSortie_1();
              newDetail.numConteneur = detail.numeroConteneur;
              newDetail.titreTransport = detail.titre;
              newDetail.typeConteneur = detail.typeColis || detail.type;
              this.bonSortie_1.detailBonSortieSidonyaDtos.push(newDetail);
            });
          }

          console.log('Conteneurs traités:', this.bonSortie_1.detailBonSortieSidonyaDtos)
        }, error => {
          this.isLoadingContainers = false;
          this.step6Completed = false; // S'assurer que l'étape 6 reste incomplète en cas d'erreur
          console.error('Erreur lors du chargement des conteneurs:', error);
          this.detailBonSorties = [];
        })

       
           // console.log(this.formatDate(.dateSortie))
        })
        console.log(numeroBon)
  }

  formatDate(date: string): any {
    return this.datePipe.transform(date, 'yyyy-MM-dd');
  }
}