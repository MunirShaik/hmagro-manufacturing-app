package com.hmagro.plough;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate; import java.util.*;
@Controller
public class WebController {
 private final PartRepository parts; private final MaterialRepository materials; private final WorkOrderRepository orders; private final StageLogRepository logs;
 private static final List<String> STAGES=List.of("Material Planning","Cutting","Drilling","Bending / Forming","Machining","Fabrication","Welding","Sub-Assembly","Final Assembly","Quality Inspection","Painting","Tagging","Finished Goods");
 public WebController(PartRepository p,MaterialRepository m,WorkOrderRepository o,StageLogRepository l){parts=p;materials=m;orders=o;logs=l;}
 @GetMapping("/") public String dashboard(Model model){
  model.addAttribute("partCount",parts.count()); model.addAttribute("materialCount",materials.count());
  model.addAttribute("orderCount",orders.count()); model.addAttribute("activeOrders",orders.findAll().stream().filter(o->!"Completed".equals(o.getStatus())).count());
  model.addAttribute("lowStock",materials.findAll().stream().filter(m->m.getStockQty()!=null && m.getReorderLevel()!=null && m.getStockQty().compareTo(m.getReorderLevel())<=0).toList());
  model.addAttribute("orders",orders.findAll()); model.addAttribute("stages",STAGES); return "dashboard";
 }
 @GetMapping("/parts") public String parts(@RequestParam(required=false) String q,Model model){
  model.addAttribute("parts",q==null||q.isBlank()?parts.findAll():parts.findByNameContainingIgnoreCaseOrPartNoContainingIgnoreCase(q,q));
  model.addAttribute("q",q); return "parts";
 }
 @GetMapping("/parts/new") public String newPart(Model m){m.addAttribute("part",new Part());return "part-form";}
 @PostMapping("/parts/save") public String savePart(@ModelAttribute Part p,RedirectAttributes ra){parts.save(p);ra.addFlashAttribute("message","Part saved successfully.");return "redirect:/parts";}
 @GetMapping("/parts/{id}/edit") public String editPart(@PathVariable Long id,Model m){m.addAttribute("part",parts.findById(id).orElseThrow());return "part-form";}
 @PostMapping("/parts/{id}/delete") public String deletePart(@PathVariable Long id){parts.deleteById(id);return "redirect:/parts";}
 @GetMapping("/materials") public String materials(Model m){m.addAttribute("materials",materials.findAll());return "materials";}
 @GetMapping("/materials/new") public String newMaterial(Model m){m.addAttribute("material",new Material());return "material-form";}
 @PostMapping("/materials/save") public String saveMaterial(@ModelAttribute Material x){materials.save(x);return "redirect:/materials";}
 @GetMapping("/materials/{id}/edit") public String editMaterial(@PathVariable Long id,Model m){m.addAttribute("material",materials.findById(id).orElseThrow());return "material-form";}
 @PostMapping("/materials/{id}/delete") public String deleteMaterial(@PathVariable Long id){materials.deleteById(id);return "redirect:/materials";}
 @GetMapping("/production") public String production(Model m){m.addAttribute("orders",orders.findAll());return "production";}
 @GetMapping("/production/new") public String newOrder(Model m){WorkOrder o=new WorkOrder();o.setOrderNo("WO-"+(System.currentTimeMillis()%1000000));o.setTargetDate(LocalDate.now().plusDays(14));m.addAttribute("order",o);return "order-form";}
 @PostMapping("/production/save") public String saveOrder(@ModelAttribute WorkOrder o){if(o.getStatus()==null)o.setStatus("Planning");orders.save(o);return "redirect:/production";}
 @GetMapping("/production/{id}") public String orderDetail(@PathVariable Long id,Model m){WorkOrder o=orders.findById(id).orElseThrow();m.addAttribute("order",o);m.addAttribute("stages",STAGES);m.addAttribute("logs",logs.findByWorkOrderIdOrderByUpdatedAtDesc(id));return "order-detail";}
 @PostMapping("/production/{id}/stage") public String updateStage(@PathVariable Long id,@RequestParam String stage,@RequestParam String status,@RequestParam(required=false) Integer quantity,@RequestParam(required=false) String assignedTo,@RequestParam(required=false) String remarks){
  WorkOrder o=orders.findById(id).orElseThrow();o.setCurrentStage(stage);
  if("Completed".equals(status) && "Tagging".equals(stage)){o.setStatus("Completed");o.setCompletedQty(o.getPlannedQty());}
  else if(!"Completed".equals(o.getStatus()))o.setStatus("In Progress");
  orders.save(o); StageLog log=new StageLog();log.setWorkOrderId(id);log.setStage(stage);log.setStatus(status);log.setQuantity(quantity);log.setAssignedTo(assignedTo);log.setRemarks(remarks);logs.save(log);
  return "redirect:/production/"+id;
 }
}
