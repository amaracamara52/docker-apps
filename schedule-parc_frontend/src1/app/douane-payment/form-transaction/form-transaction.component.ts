import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { map } from 'lodash';
import { Company } from 'src/models/Company';
import { DetailTransaction } from 'src/models/DetailTransaction';
import { ReferenceTransaction } from 'src/models/ReferenceTransaction';
import { Transaction } from 'src/models/Transaction';
import { TransactionService } from 'src/services/transaction.service';
import Swal from 'sweetalert2';



interface Declaration {
  numeroBl: string;
  montantLiquidation: number;
  montantToBePay:number;
  references: Reference[];
}

interface Reference {
  typeReference: string;
  numeroReference: string;
  montant: number;
}
@Component({
  selector: 'app-form-transaction',
  templateUrl: './form-transaction.component.html',
  styleUrl: './form-transaction.component.scss'
})
export class FormTransactionComponent  implements OnInit {
  transactionForm!: FormGroup;
  companyData: any;
  isDisabled:boolean = true;
  constructor(private fb: FormBuilder,private transactionService :TransactionService) {
    this.createForm();
  }

  ngOnInit() {
   //this.transactionForm.get('codeDeclarant')?.disable();
    // this.transactionForm.controls['codeNif'].disable();
  
  }

  createForm() {
    this.transactionForm = this.fb.group({
      codeDeclarant: ['', Validators.required],
      date: ['', Validators.required],
      codeNif: ['', Validators.required],
      office: ['', Validators.required],
      montantTransaction: [0, Validators.required],
      declarations: this.fb.array([])
    });

    // this.transactionForm.controls['codeDeclarant'].disable();
    // this.transactionForm.controls['codeNif'].disable();
  }



  get declarations() {
    return this.transactionForm.get('declarations') as FormArray;
  }

  addDeclaration() {
    const declaration = this.fb.group({
      numeroBl: ['', Validators.required],
      montantLiquidation: [0, [Validators.required, Validators.min(0)]],
      montantToBePay: [0, [Validators.required, Validators.min(0)]],
      references: this.fb.array([])
    });
    this.declarations.push(declaration);
    // declaration.controls.montantLiquidation.disable();
    // declaration.controls.montantToBePay.disable();
  }

  removeDeclaration(index: number) {
    this.declarations.removeAt(index);
  }

  getReferences(declaration: any) {
    return declaration.get('references') as FormArray;
  }

  addReference(declaration: any) {
    const reference = this.fb.group({
      typeReference: ['', Validators.required],
      numeroReference: ['', Validators.required],
      montant: [0, [Validators.required, Validators.min(0)]],
     
    });
    this.getReferences(declaration).push(reference);
  }

  removeReference(declaration: any, index: number) {
    this.getReferences(declaration).removeAt(index);
  }

  getSommeReferences(declaration: any): number {
   // console.log(declaration)
    const references = this.getReferences(declaration).value;
    let total = references.reduce((sum: number, ref: Reference) => sum + (ref.montant || 0), 0);
    this.refreshMontantToBePay(total,declaration);
    return total;
    
  }

  refreshMontantToBePay(total:number,declaration:any){
    declaration.patchValue({
      montantToBePay:total,
    })
  }


  onSubmit() {
    if (this.transactionForm.valid) {

      let transaction = new Transaction();
      transaction.codeDeclarant = this.transactionForm.value.codeDeclarant;
      transaction.dateTransaction = this.transactionForm.value.date;
      transaction.codeEntreprise = this.transactionForm.value.codeNif;
      transaction.office = this.transactionForm.value.office;
      transaction.montantTransaction = this.transactionForm.value.montantTransaction
      transaction.nombreDeclaration = this.transactionForm.value.declarations.length;

      let declarations = this.transactionForm.value.declarations;

      for (let index = 0; index < declarations.length; index++) {
        const element = declarations[index];

        let declaration = new DetailTransaction();
        const dateObject = new Date(transaction.dateTransaction);
        declaration.montantLiquidation = element.montantToBePay;
        declaration.numeroBl = element.numeroBl
        declaration.montantToBePay = element.montantToBePay
        declaration.referenceBl = dateObject.getFullYear()+""+transaction.office+"L"+declaration.numeroBl;

        let references = element.references;

        for (let index = 0; index < references.length; index++) {
          const ref = references[index];
          let reference = new ReferenceTransaction();
          reference.enumTypePaiement = ref.typeReference;
          reference.montant = ref.montant;
          reference.reference = ref.numeroReference;

          declaration.referenceTransactionDtos.push(reference);
          
        }
        transaction.detailTransactionDtos.push(declaration);
        if(this.onCompareTransactionBillToAllDeclaration()){
          this.transactionService.createTransaction(transaction).subscribe(res => {
            console.log(res)
            if(res.status === "200"){
              Swal.fire({
                title: "Enregistrement effectué!",
                text: `Transaction enregistrer avec success`,
                icon: "success"
              }).then((result: { isConfirmed: any; }) => {
                this.transactionForm.reset();
                for (let index = 0; index < declarations.length; index++) {
                  this.removeDeclaration(index)
                }
              })
            }
          })
    
         
        }else{
          if(this.transactionForm.value.declarations.length > 1){
            Swal.fire({
              title: "Transaction echoue!",
              text: `Le montant de la transaction ne correspond pas au montant des declarations`,
              icon: "error"
            }).then((result: { isConfirmed: any; }) => {
             // this.transactionForm.reset();
            })
          }else{
            Swal.fire({
              title: "Transaction echoue!",
              text: `Le montant de la transaction ne correspond pas au montant de la declaration`,
              icon: "error"
            }).then((result: { isConfirmed: any; }) => {
            //  this.transactionForm.reset();
            })
          }
        }

       
        
      }



      // // transaction.detailTransactionDtos = this.transactionForm.value.declarations;
      // transaction.montantTransaction = this.transactionForm.value.montantTransaction;
      // //console.log(transaction);
      
      // var somme = 0;
      // for (let i = 0; i < this.transactionForm.value.declarations.length; i++) {
      //   somme += this.transactionForm.value.declarations[i].montantLiquidation;
      // }
      // console.log(somme);
      // console.log(this.transactionForm.value.montantTransaction);

      // if(this.transactionForm.get('montantTransaction')?.value === somme){
      //   console.log('Transaction enregistrée:', this.transactionForm.value);


      // }

     
    }
  }



    getCompany(declaration:any) {
      const dateObject = new Date(this.transactionForm.get('date')?.value);
      const reference = dateObject.getFullYear()+""+this.transactionForm.get('office')?.value+"L"+declaration.get('numeroBl')?.value
      console.log(reference)
      
      if(this.transactionForm.get('office')?.valid && declaration.get('numeroBl')?.valid && this.transactionForm.get('date')?.valid){
        return this.transactionService.getcompany(reference).subscribe(res =>{
          this.companyData =res; 
          console.log(res.montant)
          // this.displayInfoPaiement(this.companyData)
          // declaration.setValue({
          //   montantLiquidation: this.companyData.montant
          // })
          this.displayInfoPaiement(this.companyData,declaration)
          console.log(declaration)
        })
      }
  
      return this.transactionService.getcompany(reference).subscribe(res =>{
        this.companyData =res; 
        // declaration.setValue({
        //   montantLiquidation: this.companyData.montant
        // })

        this.displayInfoPaiement(this.companyData,declaration)
       console.log(res)
      })
    }
  
    // display(){
  
    // }
  
    displayInfoPaiement(res:Company,declaration:any){
      declaration.patchValue({
        montantLiquidation: res.montant,
      })
  
      this.transactionForm.patchValue({
        codeDeclarant:res.codeDeclarant,
        codeNif:res.codeEntreprise
      })
  
      // this.transactionForm.get('declarantCode')?.disable();
      // this.transactionForm.get('nifCode')?.disable();
      // this.transactionForm.get('declarationAmount')?.disable();
    }

    onCompareTransactionBillToAllDeclaration():boolean{
        let isCheck = false;

         let montantTransaction = this.transactionForm.value.montantTransaction
         let declarations =    this.transactionForm.value.declarations;
         let sommeDeclaration = 0;

         for (let index = 0; index < declarations.length; index++) {
          const element = declarations[index];
          sommeDeclaration +=element.montantToBePay;
         }

         if(montantTransaction === sommeDeclaration){
          isCheck = true;
         }

        return isCheck;
    }
}


