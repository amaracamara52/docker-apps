import { Component } from '@angular/core';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TokenStorageService } from 'src/app/core/services/token-storage.service';
import { DetailTransaction } from 'src/models/DetailTransaction';
import { Transaction } from 'src/models/Transaction';

import { ExcelService } from 'src/services/excel.service';
import { PdfService } from 'src/services/pdf.service';
import { TransactionService } from 'src/services/transaction.service';
import { UtilisateurService } from 'src/services/utilisateur.service';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-list-payement',
  templateUrl: './list-payement.component.html',
  styleUrl: './list-payement.component.scss'
})
export class ListPayementComponent {
  transactions: any[] = [];
  totalItems: number = 0;
  itemsPerPage: number = 10;
  currentPage: number = 1;
  dateDebut: Date = new Date();
  dateFin: Date = new Date();
  role ={ isDouane: false, isGuceg: false, isLivreur: false} 
  parentProperty: any;
  title: string = "Statut de validation du paiement";
  transaction = new Transaction();
  constructor(private transactionService: TransactionService,private utilisateurService:UtilisateurService,private modalService: NgbModal) {}

  filters = { startDate: '', endDate: '', status: '' };

  ngOnInit(): void {
    this.getTransaction();

   // this.getRole()
    
  }

  getRole(){  
   this.utilisateurService.currentLogin().subscribe(res => {
      switch (res.roles[0]) {
        case 'DOUANE':
          this.role.isDouane = true
          break;
        case 'GUCEG':
          this.role.isGuceg = true
          break;
        case 'LIVREUR':
        case 'DECLARANT':
          this.role.isLivreur = true
          break;  
        default:
          break;
      }
   })
  }

  getDate(){
    const currentDate = new Date();
    const dateString3 = `${currentDate.getFullYear()}-${currentDate.getMonth() + 1}-${currentDate.getDate()}`;
    return dateString3;
  }

  getTransaction(): void {
    this.getRole()
    this.transactionService.getTransactions().subscribe((data) => {
      console.log(data)

      if(this.role.isLivreur){
        data.data.map((res: any) =>{
          if(res.avisDouane === "VALID" && res.avisGuceg === "VALID"){
            this.transactions.push(res) 
          }
        })
      }else if(this.role.isGuceg){
        data.data.map((res: any) =>{
          if(res.avisDouane === "VALID"){
            this.transactions.push(res) 
          }
        })
      } else{
        this.transactions = data.data;
      }

    
      this.totalItems = data.page.totalPages;
    });
  }


  onPageChange(page: number): void {
    this.currentPage = page;
    this.getTransaction();
  }

  // onPageChange(page: number): void {
  //   this.currentPage = page;
  //   this.getTransaction();
  // }

  onSearch(): void {
    this.currentPage = 0;
    this.getTransaction();
  }

  // get filteredDeclarations() {
  //   return this.declarations.filter(declaration => {
  //     const matchesDate = (!this.filters.startDate || new Date(declaration.date) >= new Date(this.filters.startDate)) &&
  //                         (!this.filters.endDate || new Date(declaration.date) <= new Date(this.filters.endDate));
  //     const matchesStatus = !this.filters.status || declaration.status === this.filters.status;
  //     return matchesDate && matchesStatus;
  //   });
  // }

  toggleAllSelection(event: any) {
    const isChecked = event.target.checked;
    this.transactions.forEach(declaration => declaration.selected = isChecked);
  }

  validateSelected() {
    const selectedDeclarations = this.transactions.filter(d => d.selected);
    if (selectedDeclarations.length === 0) {
      alert('Aucune déclaration sélectionnée.');
      return;
    }
    selectedDeclarations.forEach(d => d.status = 'Validée');
  //  alert(`${selectedDeclarations.length} déclaration(s) validée(s).`);

    console.log(selectedDeclarations);

    this.transactionService.createTransactionGucegAndDeclarant(selectedDeclarations).subscribe(res => {
      console.log(res)
      if (res.status === "200") {
        Swal.fire({
          title: "Validation approuvée!",
          text: `${res.description}`,
          icon: "success"
        }).then((result: { isConfirmed: any; }) => {
          if (res.status === "200") {
        
      }})}
    })
  }

  downloadPDF(declaration: any) {
  //  this.pdfService.generatePDF(declaration);
  }

  exportToExcel() {
  //  this.excelService.exportAsExcelFile(this.filteredDeclarations, 'Declarations');
  }

  onValideGuceg(detail:DetailTransaction,status:any){
    this.transactionService.getTransaction(detail.uuid).subscribe(res => {
      detail.avisGuceg = status
      this.transaction.detailTransactionDtos.map((d: DetailTransaction) => {
        if(d.uuid === detail.uuid){
          d = detail;
        }
      }) 
      // this.transactionService.createTransaction(this.transaction).subscribe(res => {
      //   console.log(res)
      //   if (res.status == 200) {
      //     Swal.fire({
      //       title: "Validation approuvée!",
      //       text: `${res.description}`,
      //       icon: "success"
      //     }).then((result: { isConfirmed: any; }) => {
      //       if (res.status == 200) {
      //         this.getTransaction()
      //       }
      //     })
      //   }
      // })
    })
   
  }

  onValideDeclarant(detail:DetailTransaction,status:any){
    // detail.avisDeclarant = status
    // console.log(detail)
    // this.transaction.detailTransactionDtos.push(detail);
    // this.transactionService.createTransaction(this.transaction).subscribe(res => {
    //   console.log(res)
    //   if (res.status == 200) {
    //     Swal.fire({
    //       title: "Validation paiemnent effectue!",
    //       text: `${res.description}`,
    //       icon: "success"
    //     }).then((result: { isConfirmed: any; }) => {
    //       if (res.status == 200) {
    //         this.getTransaction()
    //       }
    //     })
    //   }
    // })

    this.transactionService.getTransaction(detail.uuid).subscribe(res => {
      detail.avisDeclarant = status
      this.transaction.detailTransactionDtos.map((d: DetailTransaction) => {
        if(d.uuid === detail.uuid){
          d = detail;
        }
      }) 
      // this.transactionService.createTransaction(this.transaction).subscribe(res => {
      //   console.log(res)
      //   if (res.status == 200) {
      //     Swal.fire({
      //       title: "Validation approuvée!",
      //       text: `${res.description}`,
      //       icon: "success"
      //     }).then((result: { isConfirmed: any; }) => {
      //       if (res.status == 200) {
      //         this.getTransaction()
      //       }
      //     })
      //   }
      // })
    })
  }

  openModal(content: any,statut:any) {
   this.title = "Statut de validation du paiement"
  
    this.modalService.open(content, { size: 'lg', centered: true });
    this.parentProperty = statut;
  }

  toggleCheck(row: any) {
    row.checked = !row.checked;
  }

   // Vérifie si au moins un élément est sélectionné
   get isAnySelected(): boolean {
    return this.transactions.some(item => item.selected);
  }


  

}
